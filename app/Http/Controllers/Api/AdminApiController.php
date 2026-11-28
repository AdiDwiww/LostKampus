<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Claim;
use App\Models\Laporan;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;

class AdminApiController extends Controller
{
    /**
     * Ringkasan statistik dan antrean untuk dashboard admin.
     */
    public function dashboard(Request $request): JsonResponse
    {
        $jumlahPending  = Laporan::where('status', 'pending')->count();
        $jumlahProses   = Laporan::where('status', 'proses')->count();
        $jumlahSelesai  = Laporan::where('status', 'selesai')->count();
        $jumlahDitolak  = Laporan::where('status', 'Ditolak')->count();
        $jumlahTotal    = Laporan::count();

        $jumlahKlaimPending = Claim::whereHas('laporan', fn ($q) => $q->where('tipe', 'penemuan'))
            ->where('status', 'pending')
            ->count();

        $jumlahUser = User::count();

        $recentPending = Laporan::with('user:id,name,email,nim,foto_profil')
            ->where('status', 'pending')
            ->oldest()
            ->take(5)
            ->get();

        $recentClaims = Claim::with([
                'laporan:id,judul,tipe,status,foto',
                'user:id,name,email,nim,foto_profil'
            ])
            ->whereHas('laporan', fn ($q) => $q->where('tipe', 'penemuan'))
            ->where('status', 'pending')
            ->latest()
            ->take(5)
            ->get();

        return response()->json([
            'success' => true,
            'data'    => [
                'pending_reports'        => $jumlahPending,
                'process_reports'        => $jumlahProses,
                'completed_reports'      => $jumlahSelesai,
                'rejected_reports'       => $jumlahDitolak,
                'total_reports'          => $jumlahTotal,
                'pending_claims'         => $jumlahKlaimPending,
                'total_users'            => $jumlahUser,
                'recent_pending_reports' => $recentPending,
                'recent_pending_claims'  => $recentClaims,
            ],
        ]);
    }

    /**
     * Menampilkan semua laporan dengan filter status dan pencarian (untuk admin).
     */
    public function reports(Request $request): JsonResponse
    {
        $search  = $request->query('search');
        $status  = $request->query('status');
        $perPage = (int) $request->query('per_page', 15);

        $query = Laporan::with('user:id,name,email,nim,fakultas,program_studi,foto_profil')
            ->latest();

        if ($search) {
            $query->where(function ($q) use ($search) {
                $q->where('judul', 'like', "%{$search}%")
                  ->orWhere('lokasi', 'like', "%{$search}%")
                  ->orWhereHas('user', fn ($u) => $u->where('name', 'like', "%{$search}%"));
            });
        }

        if ($status && $status !== 'all') {
            $query->where('status', $status);
        }

        $paginator = $query->paginate($perPage);

        return response()->json([
            'success' => true,
            'data'    => $paginator->items(),
            'meta'    => [
                'current_page' => $paginator->currentPage(),
                'last_page'    => $paginator->lastPage(),
                'per_page'     => $paginator->perPage(),
                'total'        => $paginator->total(),
            ],
        ]);
    }

    /**
     * Admin menyetujui laporan berstatus pending (berubah ke 'proses').
     */
    public function approveReport(Request $request, int $id): JsonResponse
    {
        $laporan = Laporan::find($id);

        if (! $laporan) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        if ($laporan->status !== 'pending') {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak dapat disetujui karena statusnya bukan "Menunggu" (pending).',
            ], 422);
        }

        $laporan->update(['status' => 'proses']);

        return response()->json([
            'success' => true,
            'message' => "Laporan \"{$laporan->judul}\" berhasil disetujui dan kini tayang di beranda.",
            'data'    => $laporan->fresh(['user:id,name,email,nim,foto_profil']),
        ]);
    }

    /**
     * Admin menolak laporan berstatus pending (berubah ke 'Ditolak').
     */
    public function rejectReport(Request $request, int $id): JsonResponse
    {
        $laporan = Laporan::find($id);

        if (! $laporan) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        if ($laporan->status !== 'pending') {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak dapat ditolak karena statusnya bukan "Menunggu" (pending).',
            ], 422);
        }

        $laporan->update(['status' => 'Ditolak']);

        return response()->json([
            'success' => true,
            'message' => "Laporan \"{$laporan->judul}\" telah ditolak.",
            'data'    => $laporan->fresh(['user:id,name,email,nim,foto_profil']),
        ]);
    }

    /**
     * Admin men-takedown laporan aktif di beranda (berstatus 'proses' menjadi 'Ditolak').
     */
    public function takedownReport(Request $request, int $id): JsonResponse
    {
        $laporan = Laporan::find($id);

        if (! $laporan) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        if ($laporan->status !== 'proses') {
            return response()->json([
                'success' => false,
                'message' => 'Hanya laporan yang aktif di beranda (proses) yang dapat di-takedown.',
            ], 422);
        }

        $laporan->update(['status' => 'Ditolak']);

        return response()->json([
            'success' => true,
            'message' => "Laporan \"{$laporan->judul}\" berhasil di-takedown dari beranda.",
            'data'    => $laporan->fresh(['user:id,name,email,nim,foto_profil']),
        ]);
    }

    /**
     * Admin menghapus laporan secara permanen beserta fotonya.
     */
    public function destroyReport(Request $request, int $id): JsonResponse
    {
        $laporan = Laporan::find($id);

        if (! $laporan) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        if ($laporan->foto) {
            Storage::disk('public')->delete($laporan->foto);
        }

        $laporan->delete();

        return response()->json([
            'success' => true,
            'message' => "Laporan \"{$laporan->judul}\" berhasil dihapus permanen.",
        ]);
    }

    /**
     * Menampilkan semua klaim masuk untuk verifikasi admin.
     */
    public function claims(Request $request): JsonResponse
    {
        $status  = $request->query('status', 'pending');
        $perPage = (int) $request->query('per_page', 15);

        $query = Claim::with([
                'laporan:id,judul,tipe,status,foto,user_id',
                'laporan.user:id,name,email,nim,foto_profil',
                'user:id,name,email,nim,fakultas,program_studi,no_hp,foto_profil'
            ])
            ->whereHas('laporan', fn ($q) => $q->where('tipe', 'penemuan'))
            ->latest();

        if ($status && $status !== 'all') {
            $query->where('status', $status);
        }

        $paginator = $query->paginate($perPage);

        return response()->json([
            'success' => true,
            'data'    => $paginator->items(),
            'meta'    => [
                'current_page' => $paginator->currentPage(),
                'last_page'    => $paginator->lastPage(),
                'per_page'     => $paginator->perPage(),
                'total'        => $paginator->total(),
            ],
        ]);
    }

    /**
     * Admin menyetujui klaim masuk (klaim -> accepted, laporan -> selesai, klaim lain -> rejected).
     */
    public function approveClaim(Request $request, int $id): JsonResponse
    {
        $claim = Claim::with('laporan')->find($id);

        if (! $claim) {
            return response()->json([
                'success' => false,
                'message' => 'Data klaim tidak ditemukan.',
            ], 404);
        }

        if ($claim->status !== 'pending') {
            return response()->json([
                'success' => false,
                'message' => 'Klaim ini sudah diproses sebelumnya.',
            ], 422);
        }

        return DB::transaction(function () use ($claim) {
            $lockedClaim   = Claim::where('id', $claim->id)->lockForUpdate()->firstOrFail();
            $lockedLaporan = Laporan::where('id', $claim->laporan_id)->lockForUpdate()->firstOrFail();

            $lockedClaim->update(['status' => 'accepted']);
            $lockedLaporan->update(['status' => 'selesai']);

            Claim::where('laporan_id', $lockedLaporan->id)
                ->where('id', '!=', $lockedClaim->id)
                ->where('status', 'pending')
                ->update(['status' => 'rejected']);

            return response()->json([
                'success' => true,
                'message' => "Klaim berhasil disetujui oleh admin. Laporan telah ditandai selesai.",
                'data'    => $lockedClaim->fresh(['laporan', 'user']),
            ]);
        });
    }

    /**
     * Admin menolak klaim masuk.
     */
    public function rejectClaim(Request $request, int $id): JsonResponse
    {
        $claim = Claim::find($id);

        if (! $claim) {
            return response()->json([
                'success' => false,
                'message' => 'Data klaim tidak ditemukan.',
            ], 404);
        }

        if ($claim->status !== 'pending') {
            return response()->json([
                'success' => false,
                'message' => 'Klaim ini sudah diproses sebelumnya.',
            ], 422);
        }

        $claim->update(['status' => 'rejected']);

        return response()->json([
            'success' => true,
            'message' => 'Klaim berhasil ditolak oleh admin.',
            'data'    => $claim->fresh(['laporan', 'user']),
        ]);
    }
}


<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Claim;
use App\Models\Laporan;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Validator;

class ClaimApiController extends Controller
{
    /**
     * Daftar klaim yang diajukan oleh pengguna saat ini (Klaim Saya).
     */
    public function index(Request $request): JsonResponse
    {
        $userId  = $request->user()->id;
        $perPage = (int) $request->query('per_page', 15);

        $paginator = Claim::with(['laporan.user:id,name,email,nim,foto_profil'])
            ->where('user_id', $userId)
            ->latest()
            ->paginate($perPage);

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
     * Daftar klaim masuk pada barang penemuan milik pengguna saat ini.
     */
    public function incoming(Request $request): JsonResponse
    {
        $userId  = $request->user()->id;
        $perPage = (int) $request->query('per_page', 15);

        $paginator = Claim::with([
                'laporan:id,judul,tipe,kategori,lokasi,foto,status,user_id',
                'user:id,name,email,nim,fakultas,program_studi,no_hp,foto_profil'
            ])
            ->whereHas('laporan', function ($query) use ($userId) {
                $query->where('user_id', $userId)
                      ->where('tipe', 'penemuan');
            })
            ->latest()
            ->paginate($perPage);

        $pendingCount = Claim::whereHas('laporan', function ($query) use ($userId) {
            $query->where('user_id', $userId)
                  ->where('tipe', 'penemuan');
        })->where('status', 'pending')->count();

        return response()->json([
            'success'       => true,
            'pending_count' => $pendingCount,
            'data'          => $paginator->items(),
            'meta'          => [
                'current_page' => $paginator->currentPage(),
                'last_page'    => $paginator->lastPage(),
                'per_page'     => $paginator->perPage(),
                'total'        => $paginator->total(),
            ],
        ]);
    }

    /**
     * Mengajukan klaim kepemilikan pada laporan penemuan barang.
     */
    public function store(Request $request, int $reportId): JsonResponse
    {
        $report = Laporan::find($reportId);

        if (! $report) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        $userId = $request->user()->id;

        if ((int) $report->user_id === (int) $userId) {
            return response()->json([
                'success' => false,
                'message' => 'Anda tidak dapat mengklaim barang pada laporan milik sendiri.',
            ], 422);
        }

        if ($report->tipe !== 'penemuan') {
            return response()->json([
                'success' => false,
                'message' => 'Klaim hanya dapat diajukan pada laporan penemuan barang.',
            ], 422);
        }

        if ($report->status !== 'proses') {
            return response()->json([
                'success' => false,
                'message' => 'Klaim hanya dapat diajukan pada laporan yang telah disetujui admin dan sedang diproses.',
            ], 422);
        }

        $existing = Claim::where('laporan_id', $report->id)
            ->where('user_id', $userId)
            ->exists();

        if ($existing) {
            return response()->json([
                'success' => false,
                'message' => 'Anda sudah mengajukan klaim untuk barang ini sebelumnya.',
            ], 422);
        }

        $validator = Validator::make($request->all(), [
            'description' => ['required', 'string', 'min:10'],
        ], [
            'description.required' => 'Deskripsi ciri kepemilikan wajib diisi.',
            'description.min'      => 'Deskripsi ciri kepemilikan minimal 10 karakter.',
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'message' => 'Validasi gagal.',
                'errors'  => $validator->errors(),
            ], 422);
        }

        $claim = Claim::create([
            'laporan_id'  => $report->id,
            'user_id'     => $userId,
            'description' => $request->description,
            'status'      => 'pending',
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Klaim kepemilikan berhasil diajukan dan menunggu verifikasi pelapor.',
            'data'    => $claim->load(['laporan.user', 'user']),
        ], 201);
    }

    /**
     * Menampilkan detail satu klaim.
     */
    public function show(Request $request, int $id): JsonResponse
    {
        $claim = Claim::with([
            'laporan.user:id,name,email,nim,no_hp,foto_profil',
            'user:id,name,email,nim,fakultas,program_studi,no_hp,foto_profil'
        ])->find($id);

        if (! $claim) {
            return response()->json([
                'success' => false,
                'message' => 'Data klaim tidak ditemukan.',
            ], 404);
        }

        $user = $request->user();
        $isClaimant = ((int) $claim->user_id === (int) $user->id);
        $isReporter = ((int) $claim->laporan->user_id === (int) $user->id);
        $isAdmin    = $user->isAdmin();

        if (! $isClaimant && ! $isReporter && ! $isAdmin) {
            return response()->json([
                'success' => false,
                'message' => 'Anda tidak memiliki hak akses untuk melihat data klaim ini.',
            ], 403);
        }

        return response()->json([
            'success' => true,
            'data'    => array_merge($claim->toArray(), [
                'is_claimant' => $isClaimant,
                'is_reporter' => $isReporter,
            ]),
        ]);
    }

    /**
     * Mengambil keputusan atas klaim (menerima atau menolak oleh pelapor).
     */
    public function decide(Request $request, int $id): JsonResponse
    {
        $claim = Claim::with('laporan')->find($id);

        if (! $claim) {
            return response()->json([
                'success' => false,
                'message' => 'Data klaim tidak ditemukan.',
            ], 404);
        }

        $user = $request->user();

        if ((int) $claim->laporan->user_id !== (int) $user->id) {
            return response()->json([
                'success' => false,
                'message' => 'Hanya pelapor penemuan barang yang berhak memutuskan klaim ini.',
            ], 403);
        }

        if ((int) $claim->user_id === (int) $user->id) {
            return response()->json([
                'success' => false,
                'message' => 'Anda tidak dapat memutuskan klaim milik Anda sendiri.',
            ], 403);
        }

        $validator = Validator::make($request->all(), [
            'decision' => ['required', 'in:accepted,rejected'],
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'message' => 'Keputusan harus berupa "accepted" atau "rejected".',
                'errors'  => $validator->errors(),
            ], 422);
        }

        return DB::transaction(function () use ($claim, $request) {
            $lockedClaim   = Claim::where('id', $claim->id)->lockForUpdate()->firstOrFail();
            $lockedLaporan = Laporan::where('id', $claim->laporan_id)->lockForUpdate()->firstOrFail();

            if ($lockedClaim->status !== 'pending') {
                return response()->json([
                    'success' => false,
                    'message' => 'Klaim ini sudah diproses sebelumnya.',
                ], 422);
            }

            if ($lockedLaporan->tipe !== 'penemuan' || $lockedLaporan->status !== 'proses') {
                return response()->json([
                    'success' => false,
                    'message' => 'Laporan tidak dalam status yang dapat menerima keputusan klaim.',
                ], 422);
            }

            if ($request->decision === 'accepted') {
                $lockedClaim->update(['status' => 'accepted']);
                $lockedLaporan->update(['status' => 'selesai']);

                Claim::where('laporan_id', $lockedLaporan->id)
                    ->where('id', '!=', $lockedClaim->id)
                    ->where('status', 'pending')
                    ->update(['status' => 'rejected']);

                return response()->json([
                    'success' => true,
                    'message' => 'Klaim kepemilikan berhasil disetujui. Laporan telah ditandai selesai.',
                    'data'    => $lockedClaim->fresh(['laporan', 'user']),
                ]);
            }

            $lockedClaim->update(['status' => 'rejected']);

            return response()->json([
                'success' => true,
                'message' => 'Klaim kepemilikan ditolak. Laporan tetap aktif untuk klaim lainnya.',
                'data'    => $lockedClaim->fresh(['laporan', 'user']),
            ]);
        });
    }
}


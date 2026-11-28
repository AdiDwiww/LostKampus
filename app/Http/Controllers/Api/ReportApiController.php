<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Category;
use App\Models\Claim;
use App\Models\Conversation;
use App\Models\Laporan;
use App\Models\PersonalAccessToken;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;
use Illuminate\Support\Facades\Validator;

class ReportApiController extends Controller
{
    /**
     * Helper untuk mendapatkan instance user dari Bearer token (jika ada).
     */
    private function resolveUser(Request $request): ?\App\Models\User
    {
        if ($request->user()) {
            return $request->user();
        }

        $token = $request->bearerToken() ?: $request->input('api_token');
        if ($token) {
            $tokenRecord = \App\Models\PersonalAccessToken::findToken($token);
            if ($tokenRecord && $tokenRecord->tokenable) {
                return $tokenRecord->tokenable;
            }
        }

        return null;
    }

    /**
     * Menampilkan daftar laporan publik (aktif/diproses).
     * Mendukung pencarian dan penyaringan berdasarkan tipe, kategori, dan status.
     */
    public function index(Request $request): JsonResponse
    {
        $search   = $request->query('search');
        $tipe     = $request->query('tipe');
        $kategori = $request->query('kategori');
        $status   = $request->query('status', 'proses');
        $perPage  = (int) $request->query('per_page', 15);

        $query = Laporan::with('user:id,name,email,nim,fakultas,program_studi,foto_profil')
            ->latest();

        if ($status && $status !== 'all') {
            $query->where('status', $status);
        }

        if ($tipe && in_array($tipe, ['hilang', 'penemuan'])) {
            $query->where('tipe', $tipe);
        }

        if ($kategori) {
            $query->where('kategori', 'like', "%{$kategori}%");
        }

        if ($search) {
            $query->where(function ($q) use ($search) {
                $q->where('judul', 'like', "%{$search}%")
                  ->orWhere('lokasi', 'like', "%{$search}%")
                  ->orWhere('deskripsi', 'like', "%{$search}%");
            });
        }

        $paginator = $query->paginate($perPage);

        $user = $this->resolveUser($request);

        $items = collect($paginator->items())->map(function ($laporan) use ($user) {
            $data = $laporan->toArray();
            $data['is_owner'] = $user ? ((int) $user->id === (int) $laporan->user_id) : false;
            return $data;
        });

        return response()->json([
            'success' => true,
            'data'    => $items,
            'meta'    => [
                'current_page' => $paginator->currentPage(),
                'last_page'    => $paginator->lastPage(),
                'per_page'     => $paginator->perPage(),
                'total'        => $paginator->total(),
            ],
        ]);
    }

    /**
     * Menampilkan detail satu laporan.
     */
    public function show(Request $request, int $id): JsonResponse
    {
        $report = Laporan::with(['user:id,name,email,nim,fakultas,program_studi,no_hp,foto_profil'])
            ->find($id);

        if (! $report) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        $user = $this->resolveUser($request);
        $hasClaimed = false;
        $claimStatus = null;
        $claimId = null;
        $conversationId = null;

        if ($user) {
            $userClaim = Claim::where('laporan_id', $report->id)
                ->where('user_id', $user->id)
                ->first();

            if ($userClaim) {
                $hasClaimed   = true;
                $claimStatus  = $userClaim->status;
                $claimId      = $userClaim->id;
            }

            $conversation = Conversation::where('laporan_id', $report->id)
                ->where(function ($q) use ($user) {
                    $q->where('reporter_id', $user->id)
                      ->orWhere('participant_id', $user->id);
                })
                ->first();

            if ($conversation) {
                $conversationId = $conversation->id;
            }
        }

        $extra = [
            'is_owner'        => $user ? ((int) $user->id === (int) $report->user_id) : false,
            'has_claimed'     => $hasClaimed,
            'claim_status'    => $claimStatus,
            'claim_id'        => $claimId,
            'conversation_id' => $conversationId,
        ];

        return response()->json([
            'success' => true,
            'data'    => array_merge($report->toArray(), $extra),
        ]);
    }

    /**
     * Membuat laporan baru (Barang Hilang atau Barang Penemuan).
     */
    public function store(Request $request): JsonResponse
    {
        $validator = Validator::make($request->all(), [
            'judul'            => ['required', 'string', 'max:255'],
            'tipe'             => ['required', 'in:hilang,penemuan'],
            'kategori'         => ['required', 'string', 'max:100'],
            'deskripsi'        => ['required', 'string'],
            'lokasi'           => ['required', 'string', 'max:255'],
            'tanggal_kejadian' => ['required', 'date'],
            'foto'             => ['nullable', 'image', 'mimes:jpeg,png,jpg,webp', 'max:2048'],
        ], [
            'foto.image' => 'File yang diunggah harus berupa gambar.',
            'foto.mimes' => 'Format foto harus berupa JPG, JPEG, PNG, atau WEBP.',
            'foto.max'   => 'Ukuran foto maksimal 2 MB.',
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'message' => 'Validasi gagal.',
                'errors'  => $validator->errors(),
            ], 422);
        }

        $fotoPath = null;
        if ($request->hasFile('foto')) {
            $fotoPath = $request->file('foto')->store('laporan_foto', 'public');
        }

        $laporan = Laporan::create([
            'user_id'          => $request->user()->id,
            'judul'            => $request->judul,
            'tipe'             => $request->tipe,
            'kategori'         => $request->kategori,
            'deskripsi'        => $request->deskripsi,
            'lokasi'           => $request->lokasi,
            'tanggal_kejadian' => $request->tanggal_kejadian,
            'foto'             => $fotoPath,
            'status'           => 'pending',
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Laporan berhasil dibuat dan sedang menunggu persetujuan admin.',
            'data'    => $laporan->load('user:id,name,email,nim,foto_profil'),
        ], 201);
    }

    /**
     * Mengedit laporan (hanya jika pemilik dan status masih pending).
     */
    public function update(Request $request, int $id): JsonResponse
    {
        $laporan = Laporan::find($id);

        if (! $laporan) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        $user = $this->resolveUser($request);

        if ((int) $laporan->user_id !== (int) $user->id) {
            return response()->json([
                'success' => false,
                'message' => 'Anda tidak memiliki hak akses untuk mengubah laporan ini.',
            ], 403);
        }

        if ($laporan->status !== 'pending') {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak dapat diedit karena statusnya sudah bukan "Menunggu" (pending).',
            ], 422);
        }

        $validator = Validator::make($request->all(), [
            'judul'            => ['required', 'string', 'max:255'],
            'tipe'             => ['required', 'in:hilang,penemuan'],
            'kategori'         => ['required', 'string', 'max:100'],
            'deskripsi'        => ['required', 'string'],
            'lokasi'           => ['required', 'string', 'max:255'],
            'tanggal_kejadian' => ['required', 'date'],
            'foto'             => ['nullable', 'image', 'mimes:jpeg,png,jpg,webp', 'max:2048'],
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'message' => 'Validasi gagal.',
                'errors'  => $validator->errors(),
            ], 422);
        }

        $fotoPath = $laporan->foto;
        if ($request->hasFile('foto')) {
            if ($fotoPath) {
                Storage::disk('public')->delete($fotoPath);
            }
            $fotoPath = $request->file('foto')->store('laporan_foto', 'public');
        }

        $laporan->update([
            'judul'            => $request->judul,
            'tipe'             => $request->tipe,
            'kategori'         => $request->kategori,
            'deskripsi'        => $request->deskripsi,
            'lokasi'           => $request->lokasi,
            'tanggal_kejadian' => $request->tanggal_kejadian,
            'foto'             => $fotoPath,
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Laporan berhasil diperbarui.',
            'data'    => $laporan->fresh(['user:id,name,email,nim,foto_profil']),
        ]);
    }

    /**
     * Menghapus laporan (pemilik jika pending/proses, atau admin).
     */
    public function destroy(Request $request, int $id): JsonResponse
    {
        $laporan = Laporan::find($id);

        if (! $laporan) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        $user    = $request->user();
        $isOwner = ((int) $laporan->user_id === (int) $user->id);
        $isAdmin = $user->isAdmin();

        if (! $isOwner && ! $isAdmin) {
            return response()->json([
                'success' => false,
                'message' => 'Anda tidak memiliki hak akses untuk menghapus laporan ini.',
            ], 403);
        }

        if (! $isAdmin && ! in_array($laporan->status, ['pending', 'proses'])) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak dapat dihapus karena statusnya sudah selesai atau ditolak.',
            ], 422);
        }

        if ($laporan->foto) {
            Storage::disk('public')->delete($laporan->foto);
        }

        $laporan->delete();

        return response()->json([
            'success' => true,
            'message' => 'Laporan berhasil dihapus.',
        ]);
    }

    /**
     * Menandai laporan kehilangan sebagai selesai (barang ditemukan oleh pemilik).
     */
    public function markAsFound(Request $request, int $id): JsonResponse
    {
        $laporan = Laporan::find($id);

        if (! $laporan) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        $user = $this->resolveUser($request);

        if ((int) $laporan->user_id !== (int) $user->id) {
            return response()->json([
                'success' => false,
                'message' => 'Hanya pemilik laporan yang dapat menandai barang telah ditemukan.',
            ], 403);
        }

        if ($laporan->tipe !== 'hilang') {
            return response()->json([
                'success' => false,
                'message' => 'Hanya laporan kehilangan yang dapat ditandai sebagai ditemukan.',
            ], 422);
        }

        if ($laporan->status !== 'proses') {
            return response()->json([
                'success' => false,
                'message' => 'Hanya laporan berstatus proses yang dapat ditandai sebagai ditemukan.',
            ], 422);
        }

        return DB::transaction(function () use ($laporan) {
            $locked = Laporan::where('id', $laporan->id)->lockForUpdate()->firstOrFail();

            $locked->update(['status' => 'selesai']);

            Claim::where('laporan_id', $locked->id)
                ->where('status', 'pending')
                ->update(['status' => 'rejected']);

            return response()->json([
                'success' => true,
                'message' => 'Laporan berhasil ditandai selesai. Barang telah ditemukan!',
                'data'    => $locked->fresh(['user:id,name,email,nim,foto_profil']),
            ]);
        });
    }

    /**
     * Mendapatkan daftar kategori barang yang tersedia.
     */
    public function categories(): JsonResponse
    {
        $categories = Category::select('id', 'name', 'slug')->get();

        if ($categories->isEmpty()) {
            $defaultCategories = [
                ['id' => 1, 'name' => 'Elektronik & Gadget', 'slug' => 'elektronik'],
                ['id' => 2, 'name' => 'Dokumen & Kartu Identitas', 'slug' => 'dokumen'],
                ['id' => 3, 'name' => 'Dompet & Tas', 'slug' => 'dompet-tas'],
                ['id' => 4, 'name' => 'Kunci & Kendaraan', 'slug' => 'kunci-kendaraan'],
                ['id' => 5, 'name' => 'Pakaian & Aksesoris', 'slug' => 'pakaian-aksesoris'],
                ['id' => 6, 'name' => 'Buku & Alat Tulis', 'slug' => 'buku-alat-tulis'],
                ['id' => 7, 'name' => 'Lain-lain', 'slug' => 'lain-lain'],
            ];
            return response()->json([
                'success' => true,
                'data'    => $defaultCategories,
            ]);
        }

        return response()->json([
            'success' => true,
            'data'    => $categories,
        ]);
    }
}


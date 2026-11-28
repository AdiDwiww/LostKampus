<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Claim;
use App\Models\Conversation;
use App\Models\Laporan;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class HistoryApiController extends Controller
{
    /**
     * Riwayat semua laporan milik pengguna saat ini.
     */
    public function reports(Request $request): JsonResponse
    {
        $user    = $request->user();
        $status  = $request->query('status');
        $tipe    = $request->query('tipe');
        $perPage = (int) $request->query('per_page', 15);

        $query = Laporan::where('user_id', $user->id)->latest();

        if ($status && $status !== 'all') {
            $query->where('status', $status);
        }

        if ($tipe && in_array($tipe, ['hilang', 'penemuan'])) {
            $query->where('tipe', $tipe);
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
     * Riwayat semua klaim kepemilikan yang diajukan oleh pengguna saat ini.
     */
    public function claims(Request $request): JsonResponse
    {
        $user    = $request->user();
        $status  = $request->query('status');
        $perPage = (int) $request->query('per_page', 15);

        $query = Claim::with(['laporan.user:id,name,email,nim,foto_profil'])
            ->where('user_id', $user->id)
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
     * Ringkasan dashboard pengguna (statistik laporan, klaim, pesan unread).
     */
    public function dashboard(Request $request): JsonResponse
    {
        $user = $request->user();

        $pendingReports   = Laporan::where('user_id', $user->id)->where('status', 'pending')->count();
        $processReports   = Laporan::where('user_id', $user->id)->where('status', 'proses')->count();
        $completedReports = Laporan::where('user_id', $user->id)->where('status', 'selesai')->count();
        $rejectedReports  = Laporan::where('user_id', $user->id)->where('status', 'Ditolak')->count();
        $totalReports     = Laporan::where('user_id', $user->id)->count();

        $incomingPendingClaims = Claim::whereHas('laporan', function ($query) use ($user) {
            $query->where('user_id', $user->id)->where('tipe', 'penemuan');
        })->where('status', 'pending')->count();

        $myClaimsCount = Claim::where('user_id', $user->id)->count();

        $unreadMessagesCount = Conversation::query()
            ->where(function ($q) use ($user) {
                $q->where('reporter_id', $user->id)
                  ->orWhere('participant_id', $user->id);
            })
            ->withCount([
                'messages as unread_count' => function ($q) use ($user) {
                    $q->whereNull('read_at')->where('sender_id', '!=', $user->id);
                },
            ])
            ->get()
            ->sum('unread_count');

        $recentReports = Laporan::where('user_id', $user->id)
            ->latest()
            ->take(5)
            ->get();

        return response()->json([
            'success' => true,
            'data'    => [
                'user'                    => $user,
                'pending_reports'         => $pendingReports,
                'process_reports'         => $processReports,
                'completed_reports'       => $completedReports,
                'rejected_reports'        => $rejectedReports,
                'total_reports'           => $totalReports,
                'incoming_pending_claims' => $incomingPendingClaims,
                'my_claims_count'         => $myClaimsCount,
                'unread_messages_count'   => $unreadMessagesCount,
                'recent_reports'          => $recentReports,
            ],
        ]);
    }
}


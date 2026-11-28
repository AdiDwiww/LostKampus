<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Conversation;
use App\Models\Laporan;
use App\Models\Message;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Validator;

class ChatApiController extends Controller
{
    /**
     * Menampilkan daftar percakapan aktif untuk pengguna saat ini.
     */
    public function conversations(Request $request): JsonResponse
    {
        $user    = $request->user();
        $perPage = (int) $request->query('per_page', 20);

        $baseQuery = Conversation::query()
            ->where(function ($q) use ($user) {
                $q->where('reporter_id', $user->id)
                  ->orWhere('participant_id', $user->id);
            });

        $paginator = (clone $baseQuery)
            ->with([
                'laporan:id,judul,tipe,status,foto',
                'reporter:id,name,email,nim,foto_profil',
                'participant:id,name,email,nim,foto_profil',
                'latestMessage',
            ])
            ->withCount([
                'messages as unread_count' => function ($q) use ($user) {
                    $q->whereNull('read_at')->where('sender_id', '!=', $user->id);
                },
            ])
            ->latest('updated_at')
            ->paginate($perPage);

        $totalUnread = Message::query()
            ->whereNull('read_at')
            ->where('sender_id', '!=', $user->id)
            ->whereHas('conversation', function ($q) use ($user) {
                $q->where('reporter_id', $user->id)
                  ->orWhere('participant_id', $user->id);
            })
            ->count();

        $items = collect($paginator->items())->map(function (Conversation $conv) use ($user) {
            $other = $conv->otherUser($user);
            $latest = $conv->latestMessage;

            return [
                'id'           => $conv->id,
                'laporan_id'   => $conv->laporan_id,
                'laporan'      => $conv->laporan,
                'unread_count' => $conv->unread_count,
                'other_user'   => $other ? [
                    'id'              => $other->id,
                    'name'            => $other->name,
                    'nim'             => $other->nim,
                    'foto_profil_url' => $other->foto_profil_url,
                ] : null,
                'latest_message' => $latest ? [
                    'id'            => $latest->id,
                    'type'          => $latest->type ?? Message::TYPE_TEXT,
                    'body'          => $latest->isLocation()
                        ? ('Lokasi: ' . ($latest->location_name ?: 'Titik Pertemuan'))
                        : $latest->body,
                    'latitude'      => $latest->latitude,
                    'longitude'     => $latest->longitude,
                    'location_name' => $latest->location_name,
                    'is_me'         => (int) $latest->sender_id === (int) $user->id,
                    'created_at'    => $latest->created_at->format('d M, H:i'),
                    'timestamp'     => $latest->created_at->timestamp,
                ] : null,
                'updated_at'   => $conv->updated_at->toIso8601String(),
            ];
        });

        return response()->json([
            'success' => true,
            'data'    => $items,
            'meta'    => [
                'current_page' => $paginator->currentPage(),
                'last_page'    => $paginator->lastPage(),
                'per_page'     => $paginator->perPage(),
                'total'        => $paginator->total(),
                'total_unread' => $totalUnread,
            ],
        ]);
    }

    /**
     * Ringkasan ringan pesan belum dibaca untuk badge ikon chat & notifikasi banner.
     */
    public function unreadSummary(Request $request): JsonResponse
    {
        $user = $request->user();

        $unreadQuery = Message::query()
            ->whereNull('read_at')
            ->where('sender_id', '!=', $user->id)
            ->whereHas('conversation', function ($q) use ($user) {
                $q->where('reporter_id', $user->id)
                  ->orWhere('participant_id', $user->id);
            });

        $totalUnread = (clone $unreadQuery)->count();
        $unreadConversations = (clone $unreadQuery)
            ->distinct('conversation_id')
            ->count('conversation_id');

        $latest = (clone $unreadQuery)
            ->with([
                'sender:id,name,foto_profil',
                'conversation.laporan:id,judul',
            ])
            ->latest('id')
            ->first();

        return response()->json([
            'success' => true,
            'data'    => [
                'total_unread'         => $totalUnread,
                'unread_conversations' => $unreadConversations,
                'latest_unread'        => $latest ? [
                    'message_id'      => $latest->id,
                    'conversation_id' => $latest->conversation_id,
                    'sender_id'       => $latest->sender_id,
                    'sender_name'     => $latest->sender?->name ?? 'Mahasiswa',
                    'laporan_judul'   => $latest->conversation?->laporan?->judul ?? 'Percakapan LOSTCAMPUS',
                    'type'            => $latest->type ?? Message::TYPE_TEXT,
                    'preview'         => $latest->isLocation()
                        ? ('Berbagi lokasi: ' . ($latest->location_name ?: 'Buka rute Google Maps'))
                        : $latest->body,
                    'created_at'      => $latest->created_at->format('d M, H:i'),
                    'timestamp'       => $latest->created_at->timestamp,
                ] : null,
            ],
        ]);
    }

    /**
     * Memulai percakapan baru untuk suatu laporan (atau mengembalikan percakapan yang sudah ada).
     */
    public function start(Request $request, int $reportId): JsonResponse
    {
        $report = Laporan::find($reportId);

        if (! $report) {
            return response()->json([
                'success' => false,
                'message' => 'Laporan tidak ditemukan.',
            ], 404);
        }

        $user = $request->user();

        if ((int) $report->user_id === (int) $user->id) {
            return response()->json([
                'success' => false,
                'message' => 'Anda tidak dapat memulai chat pada laporan milik sendiri.',
            ], 422);
        }

        if ($report->status !== 'proses') {
            return response()->json([
                'success' => false,
                'message' => 'Chat hanya tersedia untuk laporan yang sudah disetujui admin dan sedang diproses.',
            ], 422);
        }

        $conversation = Conversation::firstOrCreate([
            'laporan_id'     => $report->id,
            'reporter_id'    => $report->user_id,
            'participant_id' => $user->id,
        ]);

        $conversation->load([
            'laporan:id,judul,tipe,status,foto',
            'reporter:id,name,email,nim,foto_profil',
            'participant:id,name,email,nim,foto_profil',
        ]);

        $other = $conversation->otherUser($user);

        return response()->json([
            'success' => true,
            'message' => 'Percakapan siap digunakan.',
            'data'    => [
                'id'         => $conversation->id,
                'laporan_id' => $conversation->laporan_id,
                'laporan'    => $conversation->laporan,
                'other_user' => $other ? [
                    'id'              => $other->id,
                    'name'            => $other->name,
                    'nim'             => $other->nim,
                    'foto_profil_url' => $other->foto_profil_url,
                ] : null,
            ],
        ]);
    }

    /**
     * Menampilkan detail percakapan.
     */
    public function show(Request $request, int $id): JsonResponse
    {
        $conversation = Conversation::with([
            'laporan:id,judul,tipe,status,foto,user_id',
            'reporter:id,name,email,nim,foto_profil',
            'participant:id,name,email,nim,foto_profil',
        ])->find($id);

        if (! $conversation) {
            return response()->json([
                'success' => false,
                'message' => 'Percakapan tidak ditemukan.',
            ], 404);
        }

        $user = $request->user();

        if (! $conversation->hasParticipant($user)) {
            return response()->json([
                'success' => false,
                'message' => 'Anda bukan peserta dalam percakapan ini.',
            ], 403);
        }

        $other = $conversation->otherUser($user);

        return response()->json([
            'success' => true,
            'data'    => [
                'id'         => $conversation->id,
                'laporan_id' => $conversation->laporan_id,
                'laporan'    => $conversation->laporan,
                'other_user' => $other ? [
                    'id'              => $other->id,
                    'name'            => $other->name,
                    'nim'             => $other->nim,
                    'foto_profil_url' => $other->foto_profil_url,
                ] : null,
            ],
        ]);
    }

    /**
     * Mengambil daftar pesan dalam percakapan (mendukung polling ?after={id}).
     */
    public function messages(Request $request, int $id): JsonResponse
    {
        $conversation = Conversation::find($id);

        if (! $conversation) {
            return response()->json([
                'success' => false,
                'message' => 'Percakapan tidak ditemukan.',
            ], 404);
        }

        $user = $request->user();

        if (! $conversation->hasParticipant($user)) {
            return response()->json([
                'success' => false,
                'message' => 'Anda bukan peserta dalam percakapan ini.',
            ], 403);
        }

        $after = (int) $request->query('after', 0);

        $messages = $conversation->messages()
            ->where('id', '>', $after)
            ->oldest('id')
            ->get();

        // Tandai pesan dari lawan bicara sebagai telah dibaca
        $conversation->messages()
            ->whereNull('read_at')
            ->where('sender_id', '!=', $user->id)
            ->update(['read_at' => now()]);

        $formatted = $messages->map(fn (Message $m) => $this->formatMessage($m, $user->id));

        return response()->json([
            'success' => true,
            'data'    => $formatted,
        ]);
    }

    /**
     * Mengirim pesan teks atau berbagi lokasi (sharelok) ke percakapan.
     */
    public function sendMessage(Request $request, int $id): JsonResponse
    {
        $conversation = Conversation::find($id);

        if (! $conversation) {
            return response()->json([
                'success' => false,
                'message' => 'Percakapan tidak ditemukan.',
            ], 404);
        }

        $user = $request->user();

        if (! $conversation->hasParticipant($user)) {
            return response()->json([
                'success' => false,
                'message' => 'Anda bukan peserta dalam percakapan ini.',
            ], 403);
        }

        $type = $request->input('type', Message::TYPE_TEXT);

        $rules = [
            'type' => ['sometimes', 'in:text,location'],
        ];

        if ($type === Message::TYPE_LOCATION) {
            $rules['latitude']         = ['required', 'numeric', 'between:-90,90'];
            $rules['longitude']        = ['required', 'numeric', 'between:-180,180'];
            $rules['location_name']    = ['nullable', 'string', 'max:255'];
            $rules['location_address'] = ['nullable', 'string', 'max:500'];
            $rules['body']             = ['nullable', 'string', 'max:2000'];
        } else {
            $rules['body'] = ['required', 'string', 'max:2000'];
        }

        $validator = Validator::make($request->all(), $rules, [
            'body.required'      => 'Pesan tidak boleh kosong.',
            'body.max'           => 'Pesan maksimal 2000 karakter.',
            'latitude.required'  => 'Koordinat lintang (latitude) wajib diisi.',
            'longitude.required' => 'Koordinat bujur (longitude) wajib diisi.',
            'latitude.between'   => 'Nilai latitude tidak valid.',
            'longitude.between'  => 'Nilai longitude tidak valid.',
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'message' => 'Validasi gagal.',
                'errors'  => $validator->errors(),
            ], 422);
        }

        $locationName = $type === Message::TYPE_LOCATION
            ? trim((string) $request->input('location_name', '')) ?: 'Titik Pertemuan'
            : null;

        $locationAddress = $type === Message::TYPE_LOCATION
            ? (trim((string) $request->input('location_address', '')) ?: null)
            : null;

        $body = trim((string) $request->input('body', ''));
        if ($type === Message::TYPE_LOCATION && $body === '') {
            $body = 'Lokasi: ' . $locationName;
        }

        $message = $conversation->messages()->create([
            'sender_id'        => $user->id,
            'type'             => $type,
            'body'             => $body,
            'latitude'         => $type === Message::TYPE_LOCATION ? (float) $request->latitude : null,
            'longitude'        => $type === Message::TYPE_LOCATION ? (float) $request->longitude : null,
            'location_name'    => $locationName,
            'location_address' => $locationAddress,
        ]);

        $conversation->touch();

        return response()->json([
            'success' => true,
            'message' => $type === Message::TYPE_LOCATION
                ? 'Lokasi berhasil dibagikan.'
                : 'Pesan berhasil terkirim.',
            'data'    => $this->formatMessage($message, $user->id),
        ], 201);
    }

    /**
     * Format standar respons pesan untuk aplikasi Android.
     */
    private function formatMessage(Message $m, int $currentUserId): array
    {
        return [
            'id'               => $m->id,
            'sender_id'        => $m->sender_id,
            'type'             => $m->type ?? Message::TYPE_TEXT,
            'body'             => $m->body,
            'latitude'         => $m->latitude,
            'longitude'        => $m->longitude,
            'location_name'    => $m->location_name,
            'location_address' => $m->location_address,
            'maps_url'         => $m->maps_url,
            'is_me'            => (int) $m->sender_id === $currentUserId,
            'read_at'          => $m->read_at ? $m->read_at->toIso8601String() : null,
            'created_at'       => $m->created_at->format('d M, H:i'),
            'timestamp'        => $m->created_at->timestamp,
        ];
    }
}

<?php

namespace App\Models;

use DateTimeInterface;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Support\Str;

class PersonalAccessToken extends Model
{
    use HasFactory;

    protected $fillable = [
        'name',
        'token',
        'abilities',
        'last_used_at',
        'expires_at',
    ];

    protected $casts = [
        'abilities'    => 'json',
        'last_used_at' => 'datetime',
        'expires_at'   => 'datetime',
    ];

    public function tokenable()
    {
        return $this->morphTo();
    }

    /**
     * Buat token baru untuk model (misal User).
     */
    public static function createTokenFor(Model $tokenable, string $name = 'api-token', ?DateTimeInterface $expiresAt = null): array
    {
        $plainToken = Str::random(40) . bin2hex(random_bytes(12));
        $hashedToken = hash('sha256', $plainToken);

        $tokenInstance = new static();
        $tokenInstance->tokenable_type = get_class($tokenable);
        $tokenInstance->tokenable_id   = $tokenable->getKey();
        $tokenInstance->name           = $name;
        $tokenInstance->token          = $hashedToken;
        $tokenInstance->abilities      = ['*'];
        $tokenInstance->expires_at     = $expiresAt ?? now()->addDays(30);
        $tokenInstance->save();

        return [
            'accessToken'    => $tokenInstance,
            'plainTextToken' => $plainToken,
        ];
    }

    /**
     * Cari token dan pastikan belum kedaluwarsa.
     */
    public static function findToken(string $plainTextToken): ?static
    {
        $hashedToken = hash('sha256', $plainTextToken);
        $token = static::where('token', $hashedToken)->first();

        if (! $token) {
            return null;
        }

        if ($token->expires_at && $token->expires_at->isPast()) {
            $token->delete();
            return null;
        }

        $token->update(['last_used_at' => now()]);

        return $token;
    }
}


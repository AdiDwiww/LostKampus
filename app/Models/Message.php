<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Message extends Model
{
    public const TYPE_TEXT = 'text';
    public const TYPE_LOCATION = 'location';

    protected $fillable = [
        'conversation_id',
        'sender_id',
        'type',
        'body',
        'latitude',
        'longitude',
        'location_name',
        'location_address',
        'read_at',
    ];

    protected function casts(): array
    {
        return [
            'latitude'  => 'float',
            'longitude' => 'float',
            'read_at'   => 'datetime',
        ];
    }

    public function conversation()
    {
        return $this->belongsTo(Conversation::class);
    }

    public function sender()
    {
        return $this->belongsTo(User::class, 'sender_id');
    }

    public function isLocation(): bool
    {
        return $this->type === self::TYPE_LOCATION
            && $this->latitude !== null
            && $this->longitude !== null;
    }

    public function getMapsUrlAttribute(): ?string
    {
        if (! $this->isLocation()) {
            return null;
        }

        return sprintf(
            'https://www.google.com/maps/dir/?api=1&destination=%s,%s',
            $this->latitude,
            $this->longitude
        );
    }
}

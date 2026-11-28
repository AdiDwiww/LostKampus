<?php

namespace App\Models;

use Database\Factories\LaporanFactory;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Support\Facades\Storage;

class Laporan extends Model
{
    /** @use HasFactory<LaporanFactory> */
    use HasFactory;

    protected $fillable = [
        'user_id',
        'judul',
        'tipe',
        'kategori',
        'deskripsi',
        'lokasi',
        'tanggal_kejadian',
        'foto',
        'status',
    ];

    protected $appends = [
        'foto_url',
    ];

    public function getFotoUrlAttribute(): ?string
    {
        if ($this->foto && Storage::disk('public')->exists($this->foto)) {
            if (request() && request()->hasHeader('X-Forwarded-Host')) {
                $proto = request()->header('X-Forwarded-Proto', 'https');
                $host = request()->header('X-Forwarded-Host');
                return $proto . '://' . $host . '/storage/' . $this->foto;
            }
            return asset('storage/' . $this->foto);
        }
        return null;
    }

    public function user()
    {
        return $this->belongsTo(User::class);
    }

    public function claims()
{
    return $this->hasMany(Claim::class, 'laporan_id');
}

public function conversations()
{
    return $this->hasMany(Conversation::class, 'laporan_id');
}
}

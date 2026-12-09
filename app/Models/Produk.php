<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Produk extends Model
{
    protected $table = 'produk';

    protected $fillable = [
        'layanan_id',
        'nama',
        'tipe',
        'gambar_url',
        'is_terlaris',
        'urutan',
        'aktif',
    ];

    protected $casts = [
        'is_terlaris' => 'boolean',
        'aktif' => 'boolean',
        'urutan' => 'integer',
    ];

    public function isCustom(): bool
    {
        return $this->tipe === 'custom';
    }

    // Produk aktif beserta varian, harga bertingkat, dan spesifikasinya (satu kali query besar)
    public function scopeUntukApi($query)
    {
        return $query->where('aktif', true)
            ->with([
                'varian' => fn ($q) => $q->where('aktif', true),
                'varian.hargaTingkat',
                'spesifikasiGrup.opsi',
            ])
            ->orderBy('urutan')
            ->orderBy('id');
    }

    public function layanan(): BelongsTo
    {
        return $this->belongsTo(Layanan::class, 'layanan_id');
    }

    public function varian(): HasMany
    {
        return $this->hasMany(Varian::class, 'produk_id')->orderBy('id');
    }

    public function spesifikasiGrup(): HasMany
    {
        return $this->hasMany(SpesifikasiGrup::class, 'produk_id')->orderBy('urutan')->orderBy('id');
    }
}
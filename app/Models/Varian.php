<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Varian extends Model
{
    protected $table = 'varian';

    protected $fillable = [
        'produk_id',
        'kode',
        'nama',
        'aktif',
    ];

    protected $casts = [
        'aktif' => 'boolean',
    ];

    public function produk(): BelongsTo
    {
        return $this->belongsTo(Produk::class, 'produk_id');
    }

    public function hargaTingkat(): HasMany
    {
        return $this->hasMany(HargaTingkat::class, 'varian_id')->orderBy('urutan')->orderBy('min_qty');
    }
}
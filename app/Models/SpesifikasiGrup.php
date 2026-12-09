<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class SpesifikasiGrup extends Model
{
    protected $table = 'spesifikasi_grup';

    protected $fillable = [
        'produk_id',
        'nama',
        'urutan',
    ];

    protected $casts = [
        'urutan' => 'integer',
    ];

    public function produk(): BelongsTo
    {
        return $this->belongsTo(Produk::class, 'produk_id');
    }

    public function opsi(): HasMany
    {
        return $this->hasMany(SpesifikasiOpsi::class, 'grup_id')->orderBy('urutan')->orderBy('id');
    }
}
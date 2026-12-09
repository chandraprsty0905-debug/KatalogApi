<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class PesananSpesifikasi extends Model
{
    protected $table = 'pesanan_spesifikasi';

    // Tabel ini tidak punya created_at / updated_at
    public $timestamps = false;

    protected $fillable = [
        'pesanan_id',
        'grup',
        'pilihan',
    ];

    public function pesanan(): BelongsTo
    {
        return $this->belongsTo(Pesanan::class, 'pesanan_id');
    }
}
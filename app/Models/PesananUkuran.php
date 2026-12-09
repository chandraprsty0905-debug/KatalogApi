<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class PesananUkuran extends Model
{
    protected $table = 'pesanan_ukuran';

    // Tabel ini tidak punya created_at / updated_at
    public $timestamps = false;

    protected $fillable = [
        'pesanan_id',
        'ukuran',
        'jumlah',
    ];

    protected $casts = [
        'jumlah' => 'integer',
    ];

    public function pesanan(): BelongsTo
    {
        return $this->belongsTo(Pesanan::class, 'pesanan_id');
    }
}
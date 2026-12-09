<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class HargaTingkat extends Model
{
    protected $table = 'harga_tingkat';

    protected $fillable = [
        'varian_id',
        'min_qty',
        'max_qty',
        'harga',
        'urutan',
    ];

    // max_qty = null berarti tanpa batas atas, harga = null berarti konfirmasi admin
    protected $casts = [
        'min_qty' => 'integer',
        'max_qty' => 'integer',
        'harga' => 'integer',
        'urutan' => 'integer',
    ];

    public function varian(): BelongsTo
    {
        return $this->belongsTo(Varian::class, 'varian_id');
    }
}
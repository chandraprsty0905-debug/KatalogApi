<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class SpesifikasiOpsi extends Model
{
    protected $table = 'spesifikasi_opsi';

    protected $fillable = [
        'grup_id',
        'nama',
        'urutan',
    ];

    protected $casts = [
        'urutan' => 'integer',
    ];

    public function grup(): BelongsTo
    {
        return $this->belongsTo(SpesifikasiGrup::class, 'grup_id');
    }
}
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Layanan extends Model
{
    protected $table = 'layanan';

    // Primary key berupa teks (sablon, konveksi), bukan angka otomatis
    protected $keyType = 'string';
    public $incrementing = false;

    protected $fillable = [
        'id',
        'nama',
        'deskripsi',
        'gambar_url',
        'pricelist_url',
        'urutan',
    ];

    protected $casts = [
        'urutan' => 'integer',
    ];

    public function produk(): HasMany
    {
        return $this->hasMany(Produk::class, 'layanan_id')->orderBy('urutan')->orderBy('id');
    }
}
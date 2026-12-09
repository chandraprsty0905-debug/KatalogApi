<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Pesanan extends Model
{
    protected $table = 'pesanan';

    protected $fillable = [
        'kode',
        'nama_pemesan',
        'layanan',
        'produk_id',
        'varian_id',
        'nama_produk',
        'nama_varian',
        'tipe',
        'warna_nama',
        'warna_hex',
        'jumlah_total',
        'harga_satuan',
        'total_estimasi',
        'keterangan_harga',
        'catatan',
        'status',
    ];

    protected $casts = [
        'jumlah_total' => 'integer',
        'harga_satuan' => 'integer',
        'total_estimasi' => 'integer',
    ];

    public function produk(): BelongsTo
    {
        return $this->belongsTo(Produk::class, 'produk_id');
    }

    public function varian(): BelongsTo
    {
        return $this->belongsTo(Varian::class, 'varian_id');
    }

    public function ukuran(): HasMany
    {
        return $this->hasMany(PesananUkuran::class, 'pesanan_id');
    }

    public function spesifikasi(): HasMany
    {
        return $this->hasMany(PesananSpesifikasi::class, 'pesanan_id');
    }
}
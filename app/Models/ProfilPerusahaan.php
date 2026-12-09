<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ProfilPerusahaan extends Model
{
    protected $table = 'profil_perusahaan';

    // Hanya satu baris, id diisi manual (1)
    public $incrementing = false;

    protected $fillable = [
        'id',
        'nama',
        'deskripsi',
        'sejarah',
        'alamat',
        'latitude',
        'longitude',
        'wa1',
        'wa2',
        'instagram',
        'tiktok',
        'website',
        'email',
    ];

    protected $casts = [
        'latitude' => 'float',
        'longitude' => 'float',
    ];
}
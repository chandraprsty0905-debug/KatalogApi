<?php

namespace Database\Seeders;

use App\Models\ProfilPerusahaan;
use Illuminate\Database\Seeder;

class ProfilPerusahaanSeeder extends Seeder
{
    public function run(): void
    {
        ProfilPerusahaan::updateOrCreate(['id' => 1], [
            'nama' => 'CV. Points Sukses Indonesia',
            'deskripsi' => 'Points Indonesia adalah percetakan apparel yang melayani sablon, konveksi, dan merchandise dengan semangat "Easy on Us, Easy on Points!!".',
            'sejarah' => 'Points Indonesia berdiri sejak 2019 di Makassar dan terus melayani kebutuhan apparel serta merchandise untuk brand lokal maupun nasional.',
            'alamat' => 'Ruko HCC, Jl. Perintis Kemerdekaan Blk. C No.5, Tamalanrea Indah, Kec. Tamalanrea, Kota Makassar, Sulawesi Selatan 90245',
            'latitude' => -5.1406291,
            'longitude' => 119.4855465,
            'wa1' => '6282128787270',
            'wa2' => '6282355534970',
            'instagram' => 'https://instagram.com/points.indonesia',
            'tiktok' => 'https://tiktok.com/@points.indonesia',
            'website' => 'https://pointsindonesia.com/',
            'email' => 'Points.indonesiaa@gmail.com',
        ]);

        $this->command->info('Profil perusahaan: ' . ProfilPerusahaan::count() . ' baris');
    }
}
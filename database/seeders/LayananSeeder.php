<?php

namespace Database\Seeders;

use App\Models\Layanan;
use Illuminate\Database\Seeder;

class LayananSeeder extends Seeder
{
    public function run(): void
    {
        $cloud = 'https://res.cloudinary.com/wxjrbpho/image/upload/';

        $data = [
            [
                'id' => 'sablon',
                'nama' => 'Kaos Sablon',
                'deskripsi' => 'Sablon kaos custom untuk event, komunitas, dan seragam.',
                'gambar_url' => $cloud . 'w_700,f_auto,q_auto/v1789323795/portofolio/kaos/5.webp',
                'pricelist_url' => 'https://pointsindonesia.com/pricelist/sablon/',
                'urutan' => 1,
            ],
            [
                'id' => 'konveksi',
                'nama' => 'Konveksi',
                'deskripsi' => 'PDH, PDL, jersey, rompi, jaket, workshirt, dan polo.',
                'gambar_url' => $cloud . 'w_700,f_auto,q_auto/v1789323844/portofolio/pdh-pdl/y.webp',
                'pricelist_url' => 'https://pointsindonesia.com/pricelist/konveksi/',
                'urutan' => 2,
            ],
        ];

        foreach ($data as $baris) {
            Layanan::updateOrCreate(['id' => $baris['id']], $baris);
        }

        $this->command->info('Layanan: ' . Layanan::count() . ' baris');
    }
}
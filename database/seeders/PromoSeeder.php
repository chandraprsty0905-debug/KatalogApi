<?php

namespace Database\Seeders;

use App\Models\Promo;
use Illuminate\Database\Seeder;

class PromoSeeder extends Seeder
{
    public function run(): void
    {
        $cloud = 'https://res.cloudinary.com/wxjrbpho/image/upload/w_900,f_auto,q_auto/';

        $data = [
            [
                'judul' => 'Kaos Sablon',
                'subjudul' => 'Sablon custom, bahan terjamin',
                'gambar_url' => $cloud . 'v1789403478/points-indonesia.jpg',
                'pesan_wa' => 'Halo Points Indonesia, saya ingin pesan Sablon Kaos Custom.',
                'urutan' => 1,
            ],
            [
                'judul' => 'Jersey',
                'subjudul' => 'Jersey printing, pengerjaan cepat',
                'gambar_url' => $cloud . 'v1789468906/points-indonesia-1.jpg',
                'pesan_wa' => 'Halo Points Indonesia, saya ingin pesan Jersey Printing Custom.',
                'urutan' => 2,
            ],
            [
                'judul' => 'PDH & PDL',
                'subjudul' => 'Seragam rapi untuk instansi dan komunitas',
                'gambar_url' => $cloud . 'v1789468906/points-indonesia-2.jpg',
                'pesan_wa' => 'Halo Points Indonesia, saya ingin pesan Kemeja PDH/PDL.',
                'urutan' => 3,
            ],
        ];

        foreach ($data as $baris) {
            Promo::updateOrCreate(['judul' => $baris['judul']], $baris + ['aktif' => true]);
        }

        $this->command->info('Promo: ' . Promo::count() . ' baris');
    }
}
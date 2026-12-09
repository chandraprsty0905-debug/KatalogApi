<?php

namespace Database\Seeders;

use App\Models\Ukuran;
use Illuminate\Database\Seeder;

class UkuranSeeder extends Seeder
{
    public function run(): void
    {
        $daftar = ['S', 'M', 'L', 'XL', 'XXL', 'XXXL', 'Anak'];

        foreach ($daftar as $i => $nama) {
            Ukuran::updateOrCreate(['nama' => $nama], ['urutan' => $i + 1]);
        }

        $this->command->info('Ukuran: ' . Ukuran::count() . ' baris');
    }
}
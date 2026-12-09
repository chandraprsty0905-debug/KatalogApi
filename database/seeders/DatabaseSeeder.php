<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $this->call([
            LayananSeeder::class,
            UkuranSeeder::class,
            ProdukSeeder::class,
            ProfilPerusahaanSeeder::class,
            PromoSeeder::class,
            PortofolioSeeder::class,
        ]);
    }
}
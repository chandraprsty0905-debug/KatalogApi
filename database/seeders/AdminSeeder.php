<?php

namespace Database\Seeders;

use App\Models\Admin;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;

class AdminSeeder extends Seeder
{
    public function run(): void
    {
        // ===== Daftar admin awal =====
        $daftar = [
            ['email' => 'chandraprsty0905@gmail.com', 'nama' => 'Admin Utama'],
            ['email' => '18042.smpn2pare2@gmail.com', 'nama' => 'Admin Cadangan Demo'],
        ];

        DB::transaction(function () use ($daftar) {
            foreach ($daftar as $a) {
                Admin::firstOrCreate(
                    ['email' => strtolower($a['email'])],
                    ['nama' => $a['nama'], 'aktif' => true]
                );
            }
        });

        $this->command->info('Jumlah admin di tabel: ' . Admin::count());
    }
}
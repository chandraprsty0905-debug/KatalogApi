<?php

namespace Database\Seeders;

use App\Models\Portofolio;
use Illuminate\Database\Seeder;

class PortofolioSeeder extends Seeder
{
    // true  = ikut memasukkan foto DUGAAN (yang tidak ada di server disembunyikan aplikasi)
    // false = hanya 22 foto yang sudah terkonfirmasi
    private const SERTAKAN_DUGAAN = true;

    public function run(): void
    {
        $semua = [
            // ===== Terkonfirmasi (terlihat di website mitra) =====
            ['Jaket & Rompi', 'v1789323722/portofolio/jaket-rompi/1.webp'],
            ['Jaket & Rompi', 'v1789323735/portofolio/jaket-rompi/2.webp'],
            ['Jaket & Rompi', 'v1789323744/portofolio/jaket-rompi/3.webp'],
            ['Jaket & Rompi', 'v1789323745/portofolio/jaket-rompi/4.webp'],
            ['Jaket & Rompi', 'v1789323746/portofolio/jaket-rompi/5.webp'],
            ['Jaket & Rompi', 'v1789323747/portofolio/jaket-rompi/6.webp'],
            ['Jaket & Rompi', 'v1789323748/portofolio/jaket-rompi/7.webp'],
            ['Jaket & Rompi', 'v1789323749/portofolio/jaket-rompi/8.webp'],
            ['Jaket & Rompi', 'v1789323750/portofolio/jaket-rompi/9.webp'],
            ['Jaket & Rompi', 'v1789323723/portofolio/jaket-rompi/10.webp'],
            ['Jaket & Rompi', 'v1789323725/portofolio/jaket-rompi/11.webp'],
            ['Jaket & Rompi', 'v1789323727/portofolio/jaket-rompi/12.webp'],
            ['Jaket & Rompi', 'v1789323730/portofolio/jaket-rompi/15.webp'],
            ['Jersey', 'v1789323777/portofolio/jersey/2.webp'],
            ['Jersey', 'v1789323785/portofolio/jersey/5.webp'],
            ['Kaos', 'v1789323795/portofolio/kaos/5.webp'],
            ['Merchandise', 'v1789323800/portofolio/merchandise/3.webp'],
            ['PDH & PDL', 'v1789323844/portofolio/pdh-pdl/y.webp'],
            ['PDH & PDL', 'v1789323834/portofolio/pdh-pdl/o.webp'],
            ['Wisuda & Jas Lab', 'v1789323857/portofolio/wisuda-jas-lab/wisuda5.webp'],
            ['Workshirt & Polo', 'v1789323862/portofolio/workshirt-polo/12.webp'],
            ['Workshirt & Polo', 'v1789323898/portofolio/workshirt-polo/p.webp'],
        ];

        if (self::SERTAKAN_DUGAAN) {
            $dugaan = [
                ['Jersey', 'jersey', ['1', '3', '4', '6', '7', '8']],
                ['Kaos', 'kaos', ['1', '2', '3', '4', '6', '7', '8']],
                ['Merchandise', 'merchandise', ['1', '2', '4', '5', '6']],
                ['PDH & PDL', 'pdh-pdl', ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h']],
                ['Wisuda & Jas Lab', 'wisuda-jas-lab', ['wisuda1', 'wisuda2', 'wisuda3', 'wisuda4', 'wisuda6']],
                ['Workshirt & Polo', 'workshirt-polo', ['1', '2', '3', '4', '5', '6', '7', '8', '9', '10', '11']],
            ];
            foreach ($dugaan as [$kategori, $folder, $nama]) {
                foreach ($nama as $n) {
                    $semua[] = [$kategori, "portofolio/$folder/$n.webp"];
                }
            }
        }

        // Diacak dengan pola tetap supaya tampilan "Semua" bervariasi
        mt_srand(7);
        shuffle($semua);

        foreach ($semua as [$kategori, $path]) {
            Portofolio::updateOrCreate(['path' => $path], ['kategori' => $kategori]);
        }

        $this->command->info('Portofolio: ' . Portofolio::count() . ' baris');
    }
}
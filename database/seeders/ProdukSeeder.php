<?php

namespace Database\Seeders;

use App\Models\HargaTingkat;
use App\Models\Layanan;
use App\Models\Produk;
use App\Models\SpesifikasiGrup;
use App\Models\SpesifikasiOpsi;
use App\Models\Varian;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use PhpOffice\PhpSpreadsheet\IOFactory;

class ProdukSeeder extends Seeder
{
    public function run(): void
    {
        $path = database_path('seeders/data/produk.xlsx');
        if (!file_exists($path)) {
            $this->command->error("File Excel tidak ditemukan: $path");
            return;
        }

        $buku = IOFactory::load($path);
        $sheet = $buku->getSheetByName('Sheet2') ?? $buku->getActiveSheet();
        $baris = $sheet->toArray(null, true, true, false);
        array_shift($baris); // buang baris judul

        $peringatan = [];

        // Semua dalam satu transaksi: kalau ada error, tidak ada data setengah masuk
        DB::transaction(function () use ($baris, &$peringatan) {
            $cacheProduk = [];
            $urutProduk = [];
            $spekSelesai = [];

            foreach ($baris as $r) {
                $kode = $this->bersih($r[0] ?? '');
                if ($kode === '') {
                    continue;
                }

                $layananId = strtolower($this->bersih($r[1] ?? ''));
                $namaProduk = $this->bersih($r[2] ?? '');
                $namaVarian = $this->bersih($r[3] ?? '');

                if (!Layanan::whereKey($layananId)->exists()) {
                    throw new \RuntimeException("Baris $kode: layanan '$layananId' belum ada di tabel layanan");
                }

                $grup = $this->parseSpesifikasi($r[9] ?? '');

                // ===== Produk =====
                $kunci = $layananId . '|' . $namaProduk;
                if (!isset($cacheProduk[$kunci])) {
                    $urutProduk[$layananId] = ($urutProduk[$layananId] ?? 0) + 1;
                    $cacheProduk[$kunci] = Produk::updateOrCreate(
                        ['layanan_id' => $layananId, 'nama' => $namaProduk],
                        [
                            'tipe' => count($grup) > 0 ? 'custom' : 'standar',
                            'urutan' => $urutProduk[$layananId],
                            'aktif' => true,
                        ]
                    );
                }
                $produk = $cacheProduk[$kunci];

                if (count($grup) > 0 && $produk->tipe !== 'custom') {
                    $produk->update(['tipe' => 'custom']);
                }

                // ===== Spesifikasi custom (sekali per produk) =====
                if (count($grup) > 0) {
                    if (!isset($spekSelesai[$produk->id])) {
                        SpesifikasiGrup::where('produk_id', $produk->id)->delete();
                        foreach ($grup as $i => $g) {
                            $grupBaru = SpesifikasiGrup::create([
                                'produk_id' => $produk->id,
                                'nama' => $g['nama'],
                                'urutan' => $i + 1,
                            ]);
                            foreach ($g['opsi'] as $j => $namaOpsi) {
                                SpesifikasiOpsi::create([
                                    'grup_id' => $grupBaru->id,
                                    'nama' => $namaOpsi,
                                    'urutan' => $j + 1,
                                ]);
                            }
                        }
                        $spekSelesai[$produk->id] = json_encode($grup);
                    } elseif ($spekSelesai[$produk->id] !== json_encode($grup)) {
                        $peringatan[] = "$kode: spesifikasi berbeda dari baris lain produk '$namaProduk' (yang dipakai: baris pertama)";
                    }
                }

                // ===== Varian =====
                $varian = Varian::updateOrCreate(
                    ['kode' => $kode],
                    ['produk_id' => $produk->id, 'nama' => $namaVarian, 'aktif' => true]
                );

                // ===== Harga bertingkat (kolom E sampai I) =====
                HargaTingkat::where('varian_id', $varian->id)->delete();
                $urut = 0;
                $maksSebelumnya = 0;
                for ($c = 4; $c <= 8; $c++) {
                    $t = $this->parseTingkat($r[$c] ?? '');
                    if ($t === null) {
                        continue;
                    }
                    if ($t['min'] <= $maksSebelumnya) {
                        $peringatan[] = "$kode: rentang jumlah tumpang tindih (mulai {$t['min']})";
                    }
                    $urut++;
                    HargaTingkat::create([
                        'varian_id' => $varian->id,
                        'min_qty' => $t['min'],
                        'max_qty' => $t['max'],
                        'harga' => $t['harga'],
                        'urutan' => $urut,
                    ]);
                    $maksSebelumnya = $t['max'] ?? PHP_INT_MAX;
                }
                if ($urut === 0) {
                    $peringatan[] = "$kode: tidak ada tingkat harga sama sekali";
                }
            }
        });

        // ===== Laporan =====
        $this->command->info('Layanan          : ' . Layanan::count());
        $this->command->info('Produk           : ' . Produk::count() . ' (custom: ' . Produk::where('tipe', 'custom')->count() . ')');
        $this->command->info('Varian           : ' . Varian::count());
        $this->command->info('Harga tingkat    : ' . HargaTingkat::count() . ' (harga kosong/konfirmasi admin: ' . HargaTingkat::whereNull('harga')->count() . ')');
        $this->command->info('Spesifikasi grup : ' . SpesifikasiGrup::count());
        $this->command->info('Spesifikasi opsi : ' . SpesifikasiOpsi::count());
        foreach ($peringatan as $p) {
            $this->command->warn($p);
        }
    }

    // ===== Pembantu =====
    private function bersih($nilai): string
    {
        $t = (string) ($nilai ?? '');
        $t = str_replace("\xC2\xA0", ' ', $t);
        return trim((string) preg_replace('/\s+/u', ' ', $t));
    }

    private function parseHarga(string $v): ?int
    {
        if (stripos($v, 'konfirmasi') !== false) {
            return null;
        }
        $angka = preg_replace('/\D/', '', $v);
        if ($angka === '') {
            throw new \RuntimeException("Harga tidak terbaca: '$v'");
        }
        return (int) $angka;
    }

    // Contoh sel: "1–11: 79.000"  /  "> 350 : konfirmasi admin"  /  "—"
    private function parseTingkat($nilai): ?array
    {
        $t = $this->bersih($nilai);
        if ($t === '' || $t === '—' || $t === '-') {
            return null;
        }
        $t = str_replace('–', '-', $t);

        if (preg_match('/^>\s*(\d+)\s*:\s*(.+)$/u', $t, $m)) {
            return ['min' => (int) $m[1] + 1, 'max' => null, 'harga' => $this->parseHarga($m[2])];
        }
        if (preg_match('/^(\d+)\s*-\s*(\d+)\s*:\s*(.+)$/u', $t, $m)) {
            return ['min' => (int) $m[1], 'max' => (int) $m[2], 'harga' => $this->parseHarga($m[3])];
        }
        throw new \RuntimeException("Format tingkat harga tidak dikenali: '$t'");
    }

    // Contoh: "Kaos: Kerah: O-Neck, V-Neck. Kantong: Tanpa, kanan. Lengan: Pendek, panjang."
    private function parseSpesifikasi($nilai): array
    {
        $t = $this->bersih($nilai);
        if ($t === '' || $t === '—' || $t === '-') {
            return [];
        }
        $bagian = explode(':', $t, 2);
        if (count($bagian) < 2) {
            return [];
        }
        $isi = trim($bagian[1]);

        preg_match_all(
            '/([A-Za-z\/ ]+?):\s*(.+?)(?=\.\s+[A-Z][A-Za-z\/ ]*:|\.\s*$|$)/u',
            $isi,
            $cocok,
            PREG_SET_ORDER
        );

        $hasil = [];
        foreach ($cocok as $c) {
            $nama = trim($c[1]);
            $opsi = [];
            foreach (explode(',', $c[2]) as $o) {
                $o = trim(rtrim(trim($o), '.'));
                if ($o === '') {
                    continue;
                }
                $opsi[] = mb_strtoupper(mb_substr($o, 0, 1)) . mb_substr($o, 1);
            }
            if ($nama !== '' && count($opsi) > 0) {
                $hasil[] = ['nama' => $nama, 'opsi' => $opsi];
            }
        }
        return $hasil;
    }
}
<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\SimpanPesananRequest;
use App\Models\Pesanan;
use App\Models\PesananSpesifikasi;
use App\Models\PesananUkuran;
use App\Models\Produk;
use App\Models\Varian;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;

class PesananController extends Controller
{
    // POST /api/pesanan
    public function simpan(SimpanPesananRequest $request)
    {
        $d = $request->validated();

        // ===== Produk dan varian harus aktif dan saling cocok =====
        $produk = Produk::with(['layanan', 'spesifikasiGrup.opsi'])
            ->where('aktif', true)->find($d['produkId']);
        if (!$produk) {
            throw ValidationException::withMessages(['produkId' => 'Produk tidak tersedia.']);
        }

        $varian = Varian::with('hargaTingkat')
            ->where('aktif', true)->find($d['varianId']);
        if (!$varian || (int) $varian->produk_id !== (int) $produk->id) {
            throw ValidationException::withMessages(['varianId' => 'Varian tidak sesuai dengan produk yang dipilih.']);
        }

        // ===== Jumlah per ukuran (ukuran yang sama digabung) =====
        $perUkuran = [];
        foreach ($d['ukuran'] as $u) {
            $perUkuran[$u['ukuran']] = ($perUkuran[$u['ukuran']] ?? 0) + (int) $u['jumlah'];
        }
        $total = array_sum($perUkuran);

        // ===== Spesifikasi: wajib lengkap untuk produk custom =====
        $spek = [];
        if ($produk->tipe === 'custom') {
            $dikirim = [];
            foreach ($d['spesifikasi'] ?? [] as $s) {
                $dikirim[$s['grup']] = $s['pilihan'];
            }
            foreach ($produk->spesifikasiGrup as $g) {
                $pilihan = $dikirim[$g->nama] ?? null;
                if ($pilihan === null) {
                    throw ValidationException::withMessages(['spesifikasi' => "Pilihan {$g->nama} belum diisi."]);
                }
                if (!$g->opsi->contains('nama', $pilihan)) {
                    throw ValidationException::withMessages(['spesifikasi' => "Pilihan {$g->nama} tidak valid."]);
                }
                $spek[] = ['grup' => $g->nama, 'pilihan' => $pilihan];
            }
        }

        // ===== Harga dihitung server =====
        [$harga, $totalHarga, $keterangan] = $this->hitungHarga($varian, $total);

        // ===== Simpan dalam satu transaksi =====
        $pesanan = DB::transaction(function () use ($d, $produk, $varian, $perUkuran, $total, $spek, $harga, $totalHarga, $keterangan) {
            $p = Pesanan::create([
                'kode' => $this->buatKode(),
                'nama_pemesan' => $d['namaPemesan'],
                'layanan' => $produk->layanan->nama,
                'produk_id' => $produk->id,
                'varian_id' => $varian->id,
                'nama_produk' => $produk->nama,
                'nama_varian' => $varian->nama,
                'tipe' => $produk->tipe,
                'warna_nama' => $d['warnaNama'] ?? null,
                'warna_hex' => strtoupper($d['warnaHex']),
                'jumlah_total' => $total,
                'harga_satuan' => $harga,
                'total_estimasi' => $totalHarga,
                'keterangan_harga' => $keterangan,
                'catatan' => $d['catatan'] ?? null,
                'status' => 'baru',
            ]);

            foreach ($perUkuran as $nama => $jumlah) {
                PesananUkuran::create([
                    'pesanan_id' => $p->id,
                    'ukuran' => (string) $nama,
                    'jumlah' => $jumlah,
                ]);
            }
            foreach ($spek as $s) {
                PesananSpesifikasi::create([
                    'pesanan_id' => $p->id,
                    'grup' => $s['grup'],
                    'pilihan' => $s['pilihan'],
                ]);
            }
            return $p;
        });

        $pesanan->load(['ukuran', 'spesifikasi']);
        return $this->ok($this->detail($pesanan), 201);
    }

    // GET /api/pesanan/{kode}
    public function tampil(string $kode)
    {
        $p = Pesanan::with(['ukuran', 'spesifikasi'])
            ->where('kode', strtoupper($kode))->first();
        if (!$p) {
            return $this->gagal('Pesanan tidak ditemukan', 404);
        }
        return $this->ok($this->detail($p));
    }

    // GET /api/riwayat-pesanan?kode=PI-...,PI-...  (maksimal 50 kode)
    public function riwayat(Request $request)
    {
        $kode = collect(explode(',', (string) $request->query('kode')))
            ->map(fn ($k) => strtoupper(trim($k)))
            ->filter()
            ->unique()
            ->take(50)
            ->values();

        if ($kode->isEmpty()) {
            return $this->ok([]);
        }

        $data = Pesanan::with(['ukuran', 'spesifikasi'])
            ->whereIn('kode', $kode)
            ->orderByDesc('id')
            ->get()
            ->map(fn ($p) => $this->detail($p))
            ->values();

        return $this->ok($data);
    }

    // ===== Pembantu =====

    // Mengembalikan [hargaSatuan, totalHarga, keterangan]
    private function hitungHarga(Varian $varian, int $jumlah): array
    {
        $tingkat = $varian->hargaTingkat;
        if ($tingkat->isEmpty()) {
            return [null, null, 'konfirmasi_admin'];
        }

        $minimal = (int) $tingkat->min('min_qty');
        if ($jumlah < $minimal) {
            throw ValidationException::withMessages([
                'ukuran' => "Minimal pemesanan $minimal pcs untuk varian ini.",
            ]);
        }

        $t = $tingkat->first(
            fn ($x) => $jumlah >= $x->min_qty && ($x->max_qty === null || $jumlah <= $x->max_qty)
        );
        if (!$t || $t->harga === null) {
            return [null, null, 'konfirmasi_admin'];
        }

        return [(int) $t->harga, (int) $t->harga * $jumlah, 'normal'];
    }

    // Contoh: PI-20261202-K7M2QX
    private function buatKode(): string
    {
        $huruf = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
        do {
            $acak = '';
            for ($i = 0; $i < 6; $i++) {
                $acak .= $huruf[random_int(0, strlen($huruf) - 1)];
            }
            $kode = 'PI-' . now()->format('Ymd') . '-' . $acak;
        } while (Pesanan::where('kode', $kode)->exists());

        return $kode;
    }

    private function detail(Pesanan $p): array
    {
        return [
            'kode' => $p->kode,
            'status' => $p->status,
            'namaPemesan' => $p->nama_pemesan,
            'layanan' => $p->layanan,
            'produk' => $p->nama_produk,
            'varian' => $p->nama_varian,
            'tipe' => $p->tipe,
            'warnaNama' => $p->warna_nama,
            'warnaHex' => $p->warna_hex,
            'jumlahTotal' => $p->jumlah_total,
            'hargaSatuan' => $p->harga_satuan,
            'totalEstimasi' => $p->total_estimasi,
            'keteranganHarga' => $p->keterangan_harga,
            'catatan' => $p->catatan,
            'ukuran' => $p->ukuran->map(fn ($u) => [
                'ukuran' => $u->ukuran,
                'jumlah' => $u->jumlah,
            ])->values(),
            'spesifikasi' => $p->spesifikasi->map(fn ($s) => [
                'grup' => $s->grup,
                'pilihan' => $s->pilihan,
            ])->values(),
            'dibuat' => $p->created_at?->toIso8601String(),
        ];
    }
}
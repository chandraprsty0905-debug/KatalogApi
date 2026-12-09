<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\HargaTingkat;
use App\Models\Produk;
use App\Models\Varian;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;
use Illuminate\Validation\ValidationException;

class AdminKatalogController extends Controller
{
    // DAFTAR PRODUK

    // GET /api/admin/produk
    public function produk()
    {
        $data = Produk::with('layanan')
            ->withCount([
                'varian',
                'varian as varian_aktif_count' => fn ($q) => $q->where('aktif', true),
            ])
            ->get()
            ->sort(function ($a, $b) {
                return [
                    $a->layanan?->urutan ?? 999,
                    $a->urutan,
                    $a->id
                ] <=> [
                    $b->layanan?->urutan ?? 999,
                    $b->urutan,
                    $b->id
                ];
            })
            ->map(fn ($p) => [
                'id' => $p->id,
                'layananId' => $p->layanan_id,
                'layananNama' => $p->layanan?->nama ?? $p->layanan_id,
                'nama' => $p->nama,
                'custom' => $p->isCustom(),
                'aktif' => $p->aktif,
                'jumlahVarian' => $p->varian_count,
                'jumlahVarianAktif' => $p->varian_aktif_count,
            ])
            ->values();

        return $this->ok($data);
    }

    // DAFTAR VARIAN

    // GET /api/admin/produk/{id}/varian
    public function varian(int $id)
    {
        $produk = Produk::find($id);

        if (!$produk) {
            return $this->gagal('Produk tidak ditemukan', 404);
        }

        $data = Varian::with('hargaTingkat')
            ->where('produk_id', $produk->id)
            ->orderBy('id')
            ->get()
            ->map(fn ($v) => $this->detailVarian($v))
            ->values();

        return $this->ok($data);
    }

    // AKTIF / NONAKTIF

    // PATCH /api/admin/varian/{id}/aktif
    public function ubahAktifVarian(Request $request, int $id)
    {
        $d = $request->validate(
            ['aktif' => ['required', 'boolean']],
            [
                'aktif.required' => 'Status wajib diisi.',
                'aktif.boolean' => 'Status tidak valid.',
            ]
        );

        $v = Varian::with('hargaTingkat')->find($id);

        if (!$v) {
            return $this->gagal('Jenis bahan tidak ditemukan', 404);
        }

        $aktifBaru = (bool) $d['aktif'];

        if (!$aktifBaru && $v->aktif) {
            $sisa = Varian::where('produk_id', $v->produk_id)
                ->where('aktif', true)
                ->where('id', '!=', $v->id)
                ->count();

            if ($sisa === 0) {
                return $this->gagal(
                    'Produk harus punya minimal satu jenis bahan aktif. Tambahkan bahan lain dulu sebelum menonaktifkan yang ini.',
                    422
                );
            }
        }

        $lama = $v->aktif;
        $v->aktif = $aktifBaru;
        $v->save();

        $admin = $request->attributes->get('admin');

        Log::info('Status jenis bahan diubah', [
            'varian_id' => $v->id,
            'nama' => $v->nama,
            'dari' => $lama ? 'aktif' : 'nonaktif',
            'ke' => $aktifBaru ? 'aktif' : 'nonaktif',
            'admin' => $admin?->email,
        ]);

        return $this->ok($this->detailVarian($v));
    }

    // TAMBAH VARIAN BARU

    // POST /api/admin/produk/{id}/varian
    public function tambahVarian(Request $request, int $id)
    {
        $produk = Produk::find($id);

        if (!$produk) {
            return $this->gagal('Produk tidak ditemukan', 404);
        }

        $d = $request->validate([
            'nama' => ['required', 'string', 'max:100'],
            'tingkat' => ['required', 'array', 'min:1', 'max:10'],
            'tingkat.*.min' => ['required', 'integer', 'min:1'],
            'tingkat.*.max' => ['nullable', 'integer', 'min:1'],
            'tingkat.*.harga' => [
                'present',
                'nullable',
                'integer',
                'min:1',
                'max:100000000',
            ],
        ], [
            'nama.required' => 'Nama bahan wajib diisi.',
            'nama.max' => 'Nama bahan maksimal 100 karakter.',
            'tingkat.required' => 'Harga bertingkat wajib diisi.',
            'tingkat.min' => 'Minimal harus ada satu tingkat harga.',
            'tingkat.max' => 'Maksimal hanya boleh ada 10 tingkat harga.',
            'tingkat.*.min.required' => 'Jumlah mulai wajib diisi.',
            'tingkat.*.min.min' => 'Jumlah mulai minimal 1.',
            'tingkat.*.harga.present' => 'Kolom harga wajib dikirim.',
            'tingkat.*.harga.integer' => 'Harga harus berupa angka.',
            'tingkat.*.harga.min' => 'Harga minimal Rp1.',
            'tingkat.*.harga.max' => 'Harga maksimal Rp100.000.000.',
        ]);

        $this->validasiTingkat($d['tingkat']);

        $nama = trim($d['nama']);

        $sudahAda = Varian::where('produk_id', $produk->id)
            ->whereRaw('LOWER(nama) = ?', [mb_strtolower($nama)])
            ->exists();

        if ($sudahAda) {
            return $this->gagal(
                'Nama bahan tersebut sudah digunakan pada produk ini.',
                422
            );
        }

        $admin = $request->attributes->get('admin');

        $v = DB::transaction(function () use ($produk, $nama, $d) {
            $varian = Varian::create([
                'produk_id' => $produk->id,
                'kode' => null,
                'nama' => $nama,
                'aktif' => true,
            ]);

            $this->simpanTingkat($varian, $d['tingkat']);

            return $varian->load('hargaTingkat');
        });

        Log::info('Jenis bahan baru ditambahkan', [
            'produk_id' => $produk->id,
            'varian_id' => $v->id,
            'nama' => $v->nama,
            'tingkat' => $v->hargaTingkat->map(fn ($t) => [
                'min' => $t->min_qty,
                'max' => $t->max_qty,
                'harga' => $t->harga,
            ])->values()->all(),
            'admin' => $admin?->email,
        ]);

        return $this->ok($this->detailVarian($v));
    }

    // UBAH NAMA DAN HARGA BERTINGKAT

    // PUT /api/admin/varian/{id}
    public function ubahVarian(Request $request, int $id)
    {
        $v = Varian::with('hargaTingkat')->find($id);

        if (!$v) {
            return $this->gagal('Jenis bahan tidak ditemukan', 404);
        }

        $d = $request->validate([
            'nama' => ['required', 'string', 'max:100'],
            'tingkat' => ['required', 'array', 'min:1', 'max:10'],
            'tingkat.*.min' => ['required', 'integer', 'min:1'],
            'tingkat.*.max' => ['nullable', 'integer', 'min:1'],
            'tingkat.*.harga' => [
                'present',
                'nullable',
                'integer',
                'min:1',
                'max:100000000',
            ],
        ], [
            'nama.required' => 'Nama bahan wajib diisi.',
            'nama.max' => 'Nama bahan maksimal 100 karakter.',
            'tingkat.required' => 'Harga bertingkat wajib diisi.',
            'tingkat.min' => 'Minimal harus ada satu tingkat harga.',
            'tingkat.max' => 'Maksimal hanya boleh ada 10 tingkat harga.',
            'tingkat.*.min.required' => 'Jumlah mulai wajib diisi.',
            'tingkat.*.min.min' => 'Jumlah mulai minimal 1.',
            'tingkat.*.harga.present' => 'Kolom harga wajib dikirim.',
            'tingkat.*.harga.integer' => 'Harga harus berupa angka.',
            'tingkat.*.harga.min' => 'Harga minimal Rp1.',
            'tingkat.*.harga.max' => 'Harga maksimal Rp100.000.000.',
        ]);

        $this->validasiTingkat($d['tingkat']);

        $nama = trim($d['nama']);

        $sudahAda = Varian::where('produk_id', $v->produk_id)
            ->where('id', '!=', $v->id)
            ->whereRaw('LOWER(nama) = ?', [mb_strtolower($nama)])
            ->exists();

        if ($sudahAda) {
            return $this->gagal(
                'Nama bahan tersebut sudah digunakan pada produk ini.',
                422
            );
        }

        $tingkatLama = $v->hargaTingkat->map(fn ($t) => [
            'min' => $t->min_qty,
            'max' => $t->max_qty,
            'harga' => $t->harga,
        ])->values()->all();

        $admin = $request->attributes->get('admin');

        $v = DB::transaction(function () use ($v, $nama, $d) {
            $v->nama = $nama;
            $v->save();

            $v->hargaTingkat()->delete();

            $this->simpanTingkat($v, $d['tingkat']);

            return $v->load('hargaTingkat');
        });

        Log::info('Nama atau harga jenis bahan diubah', [
            'varian_id' => $v->id,
            'nama' => $v->nama,
            'tingkat_lama' => $tingkatLama,
            'tingkat_baru' => $v->hargaTingkat->map(fn ($t) => [
                'min' => $t->min_qty,
                'max' => $t->max_qty,
                'harga' => $t->harga,
            ])->values()->all(),
            'admin' => $admin?->email,
        ]);

        return $this->ok($this->detailVarian($v));
    }

    // VALIDASI RENTANG HARGA

    private function validasiTingkat(array $tingkat): void
    {
        $jumlah = count($tingkat);

        if ($jumlah < 1 || $jumlah > 10) {
            throw ValidationException::withMessages([
                'tingkat' => 'Jumlah tingkat harga harus antara 1 sampai 10.',
            ]);
        }

        foreach ($tingkat as $i => $t) {
            $min = (int) $t['min'];
            $max = $t['max'] ?? null;
            $terakhir = $i === $jumlah - 1;

            if ($max !== null && (int) $max < $min) {
                throw ValidationException::withMessages([
                    "tingkat.$i.max" =>
                        'Batas atas tidak boleh lebih kecil dari jumlah mulai.',
                ]);
            }

            // Tingkat sebelum terakhir wajib memiliki batas maksimal.
            if (!$terakhir && $max === null) {
                throw ValidationException::withMessages([
                    "tingkat.$i.max" =>
                        'Isi batas maksimal sebelum menambahkan tingkat berikutnya.',
                ]);
            }

            // Tingkat terakhir boleh memiliki batas maksimal atau tidak.

            if ($i > 0) {
                $sebelumnya = $tingkat[$i - 1];
                $maxSebelumnya = $sebelumnya['max'] ?? null;

                if (
                    $maxSebelumnya === null ||
                    (int) $maxSebelumnya === PHP_INT_MAX ||
                    $min !== ((int) $maxSebelumnya + 1)
                ) {
                    throw ValidationException::withMessages([
                        "tingkat.$i.min" =>
                            'Rentang harus berurutan tanpa celah atau tumpang tindih. Jumlah mulai harus satu angka setelah batas atas sebelumnya.',
                    ]);
                }
            }
        }
    }

    // SIMPAN TINGKAT HARGA

    private function simpanTingkat(Varian $v, array $tingkat): void
    {
        foreach ($tingkat as $i => $t) {
            HargaTingkat::create([
                'varian_id' => $v->id,
                'min_qty' => (int) $t['min'],
                'max_qty' => isset($t['max']) ? (int) $t['max'] : null,
                'harga' => isset($t['harga']) ? (int) $t['harga'] : null,
                'urutan' => $i + 1,
            ]);
        }
    }

    // FORMAT DETAIL VARIAN

    private function detailVarian(Varian $v): array
    {
        return [
            'id' => $v->id,
            'kode' => $v->kode,
            'nama' => $v->nama,
            'aktif' => $v->aktif,
            'tingkat' => $v->hargaTingkat->map(fn ($t) => [
                'min' => $t->min_qty,
                'max' => $t->max_qty,
                'harga' => $t->harga,
            ])->values(),
        ];
    }
}

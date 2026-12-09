<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Resources\HargaTingkatResource;
use App\Http\Resources\ProdukResource;
use App\Http\Resources\SpesifikasiGrupResource;
use App\Http\Resources\VarianResource;
use App\Models\Layanan;
use App\Models\Produk;
use App\Models\Ukuran;
use App\Models\Varian;
use Illuminate\Http\Request;

class KatalogController extends Controller
{
    // GET /api/layanan  (bentuk sama dengan data class Kategori di Android)
    public function layanan()
    {
        $data = Layanan::orderBy('urutan')->get()->map(fn ($l) => [
            'id' => $l->id,
            'nama' => $l->nama,
            'deskripsi' => $l->deskripsi,
            'gambarUrl' => $l->gambar_url ?? '',
            'pricelistUrl' => $l->pricelist_url ?? '',
            'pesanWa' => 'Halo Points Indonesia, saya ingin memesan layanan ' . $l->nama . '.',
        ])->values();

        return $this->ok($data);
    }

    // GET /api/layanan/{id}/produk  (id = sablon / konveksi)
    public function produkLayanan(string $id)
    {
        if (!Layanan::whereKey($id)->exists()) {
            return $this->gagal('Layanan tidak ditemukan', 404);
        }

        $produk = Produk::untukApi()->where('layanan_id', $id)->get();
        return $this->ok($this->daftarProduk($produk));
    }

    // GET /api/produk  (opsional ?layanan=sablon)
    public function produk(Request $request)
    {
        $produk = Produk::untukApi()
            ->when($request->query('layanan'), fn ($q, $l) => $q->where('layanan_id', $l))
            ->get();

        return $this->ok($this->daftarProduk($produk));
    }

    // GET /api/produk/{id}
    public function produkDetail(int $id)
    {
        $produk = Produk::untukApi()->find($id);
        if (!$produk) {
            return $this->gagal('Produk tidak ditemukan', 404);
        }
        return $this->ok((new ProdukResource($produk))->resolve());
    }

    // GET /api/produk/{id}/varian
    public function varian(int $id)
    {
        $produk = Produk::untukApi()->find($id);
        if (!$produk) {
            return $this->gagal('Produk tidak ditemukan', 404);
        }
        return $this->ok(
            $produk->varian->map(fn ($v) => (new VarianResource($v))->resolve())->values()
        );
    }

    // GET /api/produk/{id}/spesifikasi
    public function spesifikasi(int $id)
    {
        $produk = Produk::untukApi()->find($id);
        if (!$produk) {
            return $this->gagal('Produk tidak ditemukan', 404);
        }
        return $this->ok(
            $produk->spesifikasiGrup->map(fn ($g) => (new SpesifikasiGrupResource($g))->resolve())->values()
        );
    }

    // GET /api/varian/{id}/harga
    public function harga(int $id)
    {
        $varian = Varian::with('hargaTingkat')->where('aktif', true)->find($id);
        if (!$varian) {
            return $this->gagal('Varian tidak ditemukan', 404);
        }
        return $this->ok(
            $varian->hargaTingkat->map(fn ($t) => (new HargaTingkatResource($t))->resolve())->values()
        );
    }

    // GET /api/ukuran
    public function ukuran()
    {
        return $this->ok(Ukuran::orderBy('urutan')->pluck('nama')->values());
    }

    private function daftarProduk($produk)
    {
        return $produk->map(fn ($p) => (new ProdukResource($p))->resolve())->values();
    }
}
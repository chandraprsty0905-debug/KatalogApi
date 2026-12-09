<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Portofolio;
use App\Models\ProfilPerusahaan;
use App\Models\Promo;
use Illuminate\Http\Request;

class KontenController extends Controller
{
    // GET /api/promo  (bentuk sama dengan data class Banner)
    public function promo()
    {
        $data = Promo::where('aktif', true)->orderBy('urutan')->orderBy('id')->get()
            ->map(fn ($p) => [
                'id' => $p->id,
                'judul' => $p->judul,
                'subjudul' => $p->subjudul,
                'gambarUrl' => $p->gambar_url,
                'pesanWa' => $p->pesan_wa,
            ])->values();

        return $this->ok($data);
    }

    // GET /api/portofolio  (opsional ?kategori=Jersey, bentuk sama dengan FotoPortofolio)
    public function portofolio(Request $request)
    {
        $data = Portofolio::when($request->query('kategori'), fn ($q, $k) => $q->where('kategori', $k))
            ->orderBy('id')->get()
            ->map(fn ($f) => [
                'id' => $f->id,
                'kategori' => $f->kategori,
                'path' => $f->path,
            ])->values();

        return $this->ok($data);
    }

    // GET /api/profil  (bentuk sama dengan data class Profil)
    public function profil()
    {
        $p = ProfilPerusahaan::find(1);
        if (!$p) {
            return $this->gagal('Profil belum diisi', 404);
        }

        return $this->ok([
            'nama' => $p->nama,
            'deskripsi' => $p->deskripsi,
            'sejarah' => $p->sejarah,
            'alamat' => $p->alamat,
            'latitude' => $p->latitude,
            'longitude' => $p->longitude,
            'jam' => [
                ['hari' => 'Senin – Sabtu', 'jam' => '09.00 – 18.00 WITA'],
                ['hari' => 'Minggu', 'jam' => '11.00 – 18.00 WITA'],
            ],
            'wa1' => $p->wa1,
            'wa2' => $p->wa2,
            'instagram' => $p->instagram,
            'tiktok' => $p->tiktok,
            'website' => $p->website,
            'email' => $p->email,
        ]);
    }
}
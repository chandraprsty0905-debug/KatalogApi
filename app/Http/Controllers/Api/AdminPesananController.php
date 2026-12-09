<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Pesanan;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Log;

class AdminPesananController extends Controller
{
    // GET /api/admin/pesanan  (100 pesanan terbaru, terbaru di atas)
    public function index()
    {
        $data = Pesanan::with(['ukuran', 'spesifikasi'])
            ->orderByDesc('id')
            ->limit(100)
            ->get()
            ->map(fn ($p) => $this->detail($p))
            ->values();

        return $this->ok($data);
    }

    // PATCH /api/admin/pesanan/{kode}/status
    public function ubahStatus(Request $request, string $kode)
    {
        $d = $request->validate(
            ['status' => ['required', 'string', 'in:baru,diproses,selesai,dibatalkan']],
            [
                'status.required' => 'Status wajib diisi.',
                'status.in' => 'Status tidak valid.',
            ]
        );

        $p = Pesanan::with(['ukuran', 'spesifikasi'])
            ->where('kode', strtoupper($kode))->first();
        if (!$p) {
            return $this->gagal('Pesanan tidak ditemukan', 404);
        }

        $lama = $p->status;
        $p->status = $d['status'];
        $p->save();

        $admin = $request->attributes->get('admin');
        Log::info('Status pesanan diubah', [
            'kode' => $p->kode,
            'dari' => $lama,
            'ke' => $p->status,
            'admin' => $admin?->email,
        ]);

        return $this->ok($this->detail($p));
    }

    // Bentuk sama dengan PesananController::detail supaya cocok dengan PesananDetail di aplikasi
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
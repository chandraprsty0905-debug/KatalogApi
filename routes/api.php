
<?php

use App\Http\Controllers\Api\AdminController;
use App\Http\Controllers\Api\AdminKatalogController;
use App\Http\Controllers\Api\AdminPesananController;
use App\Http\Controllers\Api\KatalogController;
use App\Http\Controllers\Api\KontenController;
use App\Http\Controllers\Api\PesananController;
use Illuminate\Support\Facades\Route;

// ===== Katalog =====
Route::get('/layanan', [KatalogController::class, 'layanan']);
Route::get('/layanan/{id}/produk', [KatalogController::class, 'produkLayanan']);
Route::get('/produk', [KatalogController::class, 'produk']);
Route::get('/produk/{id}', [KatalogController::class, 'produkDetail'])->whereNumber('id');
Route::get('/produk/{id}/varian', [KatalogController::class, 'varian'])->whereNumber('id');
Route::get('/produk/{id}/spesifikasi', [KatalogController::class, 'spesifikasi'])->whereNumber('id');
Route::get('/varian/{id}/harga', [KatalogController::class, 'harga'])->whereNumber('id');
Route::get('/ukuran', [KatalogController::class, 'ukuran']);

// ===== Konten =====
Route::get('/promo', [KontenController::class, 'promo']);
Route::get('/portofolio', [KontenController::class, 'portofolio']);
Route::get('/profil', [KontenController::class, 'profil']);

// ===== Pesanan =====
Route::post('/pesanan', [PesananController::class, 'simpan'])
    ->middleware('throttle:20,1,buat_pesanan');

Route::get('/pesanan/{kode}', [PesananController::class, 'tampil'])
    ->where('kode', 'PI-[0-9]{8}-[A-Za-z0-9]{6}')
    ->middleware('throttle:15,1,lacak_pesanan');

Route::get('/riwayat-pesanan', [PesananController::class, 'riwayat'])
    ->middleware('throttle:15,1,riwayat_pesanan');

// ===== Admin (butuh token Firebase) =====
Route::middleware(['throttle:60,1,admin', 'admin.firebase'])
    ->prefix('admin')
    ->group(function () {

        // Autentikasi admin
        Route::get('/saya', [AdminController::class, 'saya']);

        // Pesanan admin
        Route::get('/pesanan', [AdminPesananController::class, 'index']);

        Route::patch('/pesanan/{kode}/status', [AdminPesananController::class, 'ubahStatus'])
            ->where('kode', 'PI-[0-9]{8}-[A-Za-z0-9]{6}');

        // Katalog admin
        Route::get('/produk', [AdminKatalogController::class, 'produk']);

        Route::get('/produk/{id}/varian', [AdminKatalogController::class, 'varian'])
            ->whereNumber('id');

        Route::patch('/varian/{id}/aktif', [AdminKatalogController::class, 'ubahAktifVarian'])
            ->whereNumber('id');

        // Tambah varian baru
        Route::post('/produk/{id}/varian', [AdminKatalogController::class, 'tambahVarian'])
            ->whereNumber('id');

        // Ubah nama varian dan tingkat harga
        Route::put('/varian/{id}', [AdminKatalogController::class, 'ubahVarian'])
            ->whereNumber('id');
    });

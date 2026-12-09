<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pesanan', function (Blueprint $table) {
            $table->id();
            $table->string('kode', 30)->unique();
            $table->string('nama_pemesan', 100);
            $table->string('layanan', 50);
            $table->foreignId('produk_id')->nullable()->constrained('produk')->nullOnDelete();
            $table->foreignId('varian_id')->nullable()->constrained('varian')->nullOnDelete();
            $table->string('nama_produk', 100);
            $table->string('nama_varian', 100);
            $table->string('tipe', 10)->default('standar');
            $table->string('warna_nama', 50)->nullable();
            $table->string('warna_hex', 7);
            $table->unsignedInteger('jumlah_total');
            $table->unsignedBigInteger('harga_satuan')->nullable();
            $table->unsignedBigInteger('total_estimasi')->nullable();
            $table->string('keterangan_harga', 20)->default('normal');
            $table->text('catatan')->nullable();
            $table->string('status', 20)->default('baru')->index();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pesanan');
    }
};

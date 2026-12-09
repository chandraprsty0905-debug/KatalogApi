<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pesanan_spesifikasi', function (Blueprint $table) {
            $table->id();
            $table->foreignId('pesanan_id')->constrained('pesanan')->cascadeOnDelete();
            $table->string('grup', 50);
            $table->string('pilihan', 100);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pesanan_spesifikasi');
    }
};

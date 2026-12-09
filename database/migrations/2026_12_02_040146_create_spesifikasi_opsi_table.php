<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('spesifikasi_opsi', function (Blueprint $table) {
            $table->id();
            $table->foreignId('grup_id')->constrained('spesifikasi_grup')->cascadeOnDelete();
            $table->string('nama', 100);
            $table->unsignedSmallInteger('urutan')->default(0);
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('spesifikasi_opsi');
    }
};

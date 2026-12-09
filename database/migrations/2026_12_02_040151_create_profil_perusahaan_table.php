<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('profil_perusahaan', function (Blueprint $table) {
            $table->unsignedTinyInteger('id')->primary();
            $table->string('nama', 100);
            $table->text('deskripsi');
            $table->text('sejarah');
            $table->string('alamat', 300);
            $table->double('latitude');
            $table->double('longitude');
            $table->string('wa1', 20);
            $table->string('wa2', 20);
            $table->string('instagram', 200);
            $table->string('tiktok', 200);
            $table->string('website', 200);
            $table->string('email', 100);
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('profil_perusahaan');
    }
};

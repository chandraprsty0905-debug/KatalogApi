<?php

namespace App\Http\Controllers;

abstract class Controller
{
    protected function ok($data, int $kode = 200)
    {
        return response()->json(
            ['status' => 'ok', 'data' => $data],
            $kode,
            [],
            JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES
        );
    }

    protected function gagal(string $pesan, int $kode = 400)
    {
        return response()->json(
            ['status' => 'error', 'pesan' => $pesan],
            $kode,
            [],
            JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES
        );
    }
}
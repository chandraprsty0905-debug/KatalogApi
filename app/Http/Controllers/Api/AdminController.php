<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

class AdminController extends Controller
{
    // GET /api/admin/saya
    public function saya(Request $request)
    {
        $admin = $request->attributes->get('admin');

        return $this->ok([
            'email' => $admin->email,
            'nama' => $admin->nama,
        ]);
    }
}
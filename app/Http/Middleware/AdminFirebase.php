<?php

namespace App\Http\Middleware;

use App\Models\Admin;
use Closure;
use Firebase\JWT\JWT;
use Firebase\JWT\Key;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Log;
use RuntimeException;
use Symfony\Component\HttpFoundation\Response;
use Throwable;

// Memeriksa token Firebase di header Authorization, lalu memastikan pemiliknya admin
class AdminFirebase
{
    private const URL_KUNCI = 'https://www.googleapis.com/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com';
    private const KUNCI_CACHE = 'firebase_kunci_publik';
    private const KUNCI_COBA = 'firebase_kunci_coba_ambil';

    public function handle(Request $request, Closure $next): Response
    {
        $token = $request->bearerToken();
        if (!$token) {
            return $this->tolak('Perlu login admin.', 401, 'belum_login');
        }

        $idProyek = config('firebase.project_id');
        if (!$idProyek) {
            Log::error('FIREBASE_PROJECT_ID belum diisi di .env');
            return $this->tolak('Server belum dikonfigurasi.', 500, 'server');
        }

        // ===== Ambil kunci publik Google =====
        try {
            $kunci = $this->kunciPublik($this->kidDariToken($token));
        } catch (Throwable $e) {
            Log::error('Gagal mengambil kunci publik Firebase: ' . $e->getMessage());
            return $this->tolak('Tidak dapat memeriksa login saat ini. Coba lagi.', 503, 'server');
        }

        // ===== Periksa tanda tangan dan masa berlaku token =====
        try {
            JWT::$leeway = 60;
            $klaim = JWT::decode($token, $this->susunKunci($kunci));
        } catch (Throwable $e) {
            return $this->tolak('Token tidak valid atau sudah kedaluwarsa.', 401, 'token_salah');
        }

        // ===== Periksa tujuan token =====
        if (
            ($klaim->aud ?? null) !== $idProyek
            || ($klaim->iss ?? null) !== 'https://securetoken.google.com/' . $idProyek
            || empty($klaim->sub)
        ) {
            return $this->tolak('Token tidak valid.', 401, 'token_salah');
        }

        // ===== Periksa daftar admin =====
        $email = strtolower((string) ($klaim->email ?? ''));
        if ($email === '') {
            return $this->tolak('Akun ini tidak punya email.', 403, 'bukan_admin');
        }

        $admin = Admin::where('email', $email)->where('aktif', true)->first();
        if (!$admin) {
            return $this->tolak('Email ini tidak terdaftar sebagai admin.', 403, 'bukan_admin');
        }

        // ===== Periksa verifikasi email =====
        if (($klaim->email_verified ?? false) !== true) {
            return $this->tolak('Email belum diverifikasi.', 403, 'belum_verifikasi');
        }

        $request->attributes->set('admin', $admin);
        return $next($request);
    }

    // Kunci diambil ulang kalau cache kosong, atau kalau token memakai kunci baru (paling cepat 1x per menit)
    private function kunciPublik(?string $kid): array
    {
        $kunci = Cache::get(self::KUNCI_CACHE);

        $perluAmbil = !is_array($kunci)
            || ($kid !== null && !isset($kunci[$kid]) && Cache::add(self::KUNCI_COBA, 1, 60));

        if ($perluAmbil) {
            $respons = Http::timeout(10)->get(self::URL_KUNCI);
            if (!$respons->successful()) {
                throw new RuntimeException('HTTP ' . $respons->status());
            }
            $baru = $respons->json();
            if (!is_array($baru) || empty($baru)) {
                throw new RuntimeException('Respons kunci kosong');
            }
            Cache::put(self::KUNCI_CACHE, $baru, 3600);
            $kunci = $baru;
        }

        return $kunci;
    }

    private function susunKunci(array $kunci): array
    {
        $hasil = [];
        foreach ($kunci as $kid => $pem) {
            $hasil[$kid] = new Key($pem, 'RS256');
        }
        return $hasil;
    }

    private function kidDariToken(string $token): ?string
    {
        $bagian = explode('.', $token);
        if (count($bagian) !== 3) {
            return null;
        }
        $json = base64_decode(strtr($bagian[0], '-_', '+/'));
        $header = json_decode($json ?: '', true);
        return is_array($header) ? ($header['kid'] ?? null) : null;
    }

    private function tolak(string $pesan, int $status, string $kode): Response
    {
        if (in_array($status, [401, 403], true)) {
            $req = request();
            Log::warning('Akses admin ditolak', [
                'status' => $status,
                'kode' => $kode,
                'method' => $req?->method(),
                'path' => $req?->path(),
                'ip' => $req?->ip(),
            ]);
        }

        return response()->json(
            ['status' => 'error', 'pesan' => $pesan, 'kode' => $kode],
            $status,
            [],
            JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES
        );
    }
}
param(
    [string]$BaseUrlA = "http://localhost/KatalogApi_KondisiA/public/api",
    [string]$BaseUrlB = "https://localhost/KatalogApi/public/api",
    [string]$KodeDummy = "PI-20261208-WYLZHC",
    [switch]$TanpaJeda
)

$rootKatalogApi = Split-Path -Parent $PSScriptRoot
$apkRelease = Join-Path $rootKatalogApi "KatalogPoints\KatalogPoints\app\build\outputs\apk\release\app-release-unsigned.apk"
$logKondisiB = Join-Path $rootKatalogApi "storage\logs\laravel.log"

function Invoke-ApiInspect {
    param([string]$Url, [string]$AuthHeader = "")
    $argsList = @("-k", "-s", "-i", "--max-time", "5", $Url)
    if ($AuthHeader -ne "") {
        $argsList = @("-k", "-s", "-i", "--max-time", "5", "-H", "Authorization: $AuthHeader", $Url)
    }
    $raw = (& curl.exe @argsList) -join "`n"
    $lines = $raw -split "`r?`n"
    return [PSCustomObject]@{
        Status = ($lines | Where-Object { $_ -match "^HTTP/" } | Select-Object -First 1)
        XCTO   = ($lines | Where-Object { $_ -match "^X-Content-Type-Options:" } | Select-Object -First 1)
        XFO    = ($lines | Where-Object { $_ -match "^X-Frame-Options:" } | Select-Object -First 1)
        XPB    = ($lines | Where-Object { $_ -match "^X-Powered-By:" } | Select-Object -First 1)
        Cache  = ($lines | Where-Object { $_ -match "^Cache-Control:" } | Select-Object -First 1)
    }
}

function Invoke-RateLimitBurst {
    param([string]$Label, [string]$Url, [int]$Count = 18)
    Write-Output "  [$Label] Mengirim $Count request beruntun ke $Url ..."
    $hasil200 = 0
    $hasil429 = 0
    $lainnya = 0
    1..$Count | ForEach-Object {
        $code = & curl.exe -k -s --max-time 5 -o NUL -w "%{http_code}" $Url
        if ($code -eq "200") { $hasil200++ }
        elseif ($code -eq "429") { $hasil429++ }
        else { $lainnya++ }
        Write-Output ("    Req {0,2} -> HTTP {1}" -f $_, $code)
    }
    Write-Output "  Ringkasan [$Label]: HTTP 200 = $hasil200 | HTTP 429 = $hasil429 | Lainnya = $lainnya"
}

Write-Output "====================================================================="
Write-Output "  DEMO LIVE KEAMANAN: KONDISI A (e3bedf7)  VS  KONDISI B (HARDENED)  "
Write-Output "====================================================================="
Write-Output ""

# ---------------- TAHAP 1: KONDISI A ----------------
Write-Output ">>> TAHAP 1: KONDISI A (HTTP Polos, Tanpa Hardening) <<<"
Write-Output "Target A: $BaseUrlA"
$cekA = Invoke-ApiInspect -Url "$BaseUrlA/admin/pesanan"
if (-not $cekA.Status) {
    Write-Output "GAGAL: Target Kondisi A tidak merespons. Pastikan Apache & MySQL XAMPP aktif dan folder KatalogApi_KondisiA tersedia."
    exit 1
}

Write-Output "1. Akses /admin/pesanan tanpa token:"
Write-Output "   Status  : $($cekA.Status)"
Write-Output "   Header  : $($cekA.XPB) | $($cekA.Cache)"
Write-Output "   SecHdr  : XCTO='$($cekA.XCTO)' | XFO='$($cekA.XFO)'"

$cekAPalsu = Invoke-ApiInspect -Url "$BaseUrlA/admin/pesanan" -AuthHeader "Bearer token.palsu.123"
Write-Output "2. Akses /admin/pesanan token palsu (perhatikan di Wireshark filter 'http'):"
Write-Output "   Status  : $($cekAPalsu.Status)"

Write-Output "3. Uji BOLA /pesanan/$KodeDummy 18x (throttle:60,1 pada Kondisi A):"
Invoke-RateLimitBurst -Label "Kondisi A" -Url "$BaseUrlA/pesanan/$KodeDummy" -Count 18

if (-not $TanpaJeda) {
    Write-Output ""
    Read-Host "Jeda opsional (ganti filter Wireshark ke 'tls' jika dipakai). Tekan ENTER untuk lanjut ke KONDISI B"
}

# ---------------- TAHAP 2: KONDISI B ----------------
Write-Output ""
Write-Output ">>> TAHAP 2: KONDISI B (HTTPS/TLS + SecurityHeaders + Rate Limit + Log) <<<"
Write-Output "Target B: $BaseUrlB"

# Reset cache file rate limiter agar 1..15 = 200 dan 16..18 = 429 tampil bersih saat demo
Push-Location $rootKatalogApi
& php artisan cache:clear | Out-Null
Pop-Location

$cekB = Invoke-ApiInspect -Url "$BaseUrlB/admin/pesanan"
if (-not $cekB.Status) {
    Write-Output "CATATAN: Port 443 tidak merespons, fallback ke HTTP lokal."
    $BaseUrlB = "http://localhost/KatalogApi/public/api"
    $cekB = Invoke-ApiInspect -Url "$BaseUrlB/admin/pesanan"
}

Write-Output "1. Akses /admin/pesanan tanpa token (3x):"
1..3 | ForEach-Object {
    $res = Invoke-ApiInspect -Url "$BaseUrlB/admin/pesanan"
    Write-Output "   Percobaan $_ -> $($res.Status) | $($res.XCTO) | $($res.XFO) | X-Powered-By='$($res.XPB)'"
}

Write-Output "2. Akses /admin/pesanan token palsu (3x):"
1..3 | ForEach-Object {
    $res = Invoke-ApiInspect -Url "$BaseUrlB/admin/pesanan" -AuthHeader "Bearer token.palsu.123"
    Write-Output "   Percobaan $_ -> $($res.Status)"
}

Write-Output "3. Uji Rate Limiting /pesanan/$KodeDummy 18x (throttle:15,1 pada Kondisi B):"
Invoke-RateLimitBurst -Label "Kondisi B" -Url "$BaseUrlB/pesanan/$KodeDummy" -Count 18

Write-Output ""
Write-Output "4. Log deteksi penolakan 401 terbaru (tanpa mencetak token):"
if (Test-Path $logKondisiB) {
    Get-Content $logKondisiB -Tail 6
}

Write-Output ""
Write-Output "5. Uji otomatis Laravel (php artisan test):"
Push-Location $rootKatalogApi
& php artisan test
Pop-Location

Write-Output ""
Write-Output "6. Verifikasi APK Release R8 Mobile KatalogPoints:"
if (Test-Path $apkRelease) {
    Get-Item $apkRelease | Select-Object Name, @{N='SizeMB';E={[math]::Round($_.Length/1MB,2)}} | Format-Table -AutoSize
} else {
    Write-Output "File APK release belum ditemukan di: $apkRelease"
}

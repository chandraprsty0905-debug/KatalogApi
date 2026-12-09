param(
    [string]$BaseUrl = "https://localhost/KatalogApi/public/api",
    [string]$KodeDummy = "PI-20261208-WYLZHC"
)

$logFile = Join-Path $PSScriptRoot "bukti-uji-kondisi-b.txt"
$lines = @()
$lines += "=== BUKTI UJI EKSPERIMEN KONDISI B ==="
$lines += "Waktu: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"

# Cek apakah HTTPS (port 443) aktif di XAMPP menggunakan curl.exe
$testHttps = & curl.exe -k -s -o NUL -w "%{http_code}" "$BaseUrl/layanan" 2>$null
if ($LASTEXITCODE -ne 0 -or $testHttps -eq "000") {
    $lines += "CATATAN: Port 443 (HTTPS) XAMPP belum aktif/terkonfigurasi (curl code: $testHttps)."
    $BaseUrl = "http://localhost/KatalogApi/public/api"
    $lines += "Fallback uji fungsional kontrol Kondisi B ke: $BaseUrl"
} else {
    $lines += "Target HTTPS aktif: $BaseUrl"
}
$lines += ""

function Invoke-CurlCheck {
    param([string]$Url, [string]$AuthHeader = "")
    $argsList = @("-k", "-s", "-i", $Url)
    if ($AuthHeader -ne "") {
        $argsList = @("-k", "-s", "-i", "-H", "Authorization: $AuthHeader", $Url)
    }
    $raw = (& curl.exe @argsList) -join "`n"
    $statusLine = ($raw -split "`r?`n" | Where-Object { $_ -match "^HTTP/" } | Select-Object -First 1)
    $xcto = ($raw -split "`r?`n" | Where-Object { $_ -match "^X-Content-Type-Options:" } | Select-Object -First 1)
    $xfo = ($raw -split "`r?`n" | Where-Object { $_ -match "^X-Frame-Options:" } | Select-Object -First 1)
    $xpb = ($raw -split "`r?`n" | Where-Object { $_ -match "^X-Powered-By:" } | Select-Object -First 1)
    return [PSCustomObject]@{
        Status = $statusLine
        XCTO = $xcto
        XFO = $xfo
        XPB = $xpb
    }
}

$lines += "--- 1. Cek Security Headers & E2 Admin Tanpa Token (3x) ---"
1..3 | ForEach-Object {
    $res = Invoke-CurlCheck -Url "$BaseUrl/admin/pesanan"
    $lines += "Percobaan $_ -> $($res.Status) | $($res.XCTO) | $($res.XFO) | X-Powered-By='$($res.XPB)'"
}

$lines += ""
$lines += "--- 2. Cek E2 Admin Token Palsu (3x) ---"
1..3 | ForEach-Object {
    $res = Invoke-CurlCheck -Url "$BaseUrl/admin/pesanan" -AuthHeader "Bearer token.palsu.123"
    $lines += "Percobaan $_ -> $($res.Status)"
}

$lines += ""
$lines += "--- 3. Cek Rate Limiting Anti-Enumerasi GET /pesanan/{kode} (throttle:15,1) ---"
1..18 | ForEach-Object {
    $code = & curl.exe -k -s -o NUL -w "%{http_code}" "$BaseUrl/pesanan/$KodeDummy"
    $lines += "Request $_ -> HTTP $code"
}

$lines | Set-Content -Path $logFile -Encoding UTF8
$lines | ForEach-Object { Write-Output $_ }
Write-Output ""
Write-Output "Log tersimpan di: $logFile"

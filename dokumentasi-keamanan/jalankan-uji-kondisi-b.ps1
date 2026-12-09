param(
    [string]$BaseUrl = "https://localhost/KatalogApi/public/api",
    [string]$KodeDummy = "PI-20261208-WYLZHC",
    [switch]$AllowSelfSigned
)

if ($AllowSelfSigned) {
    [System.Net.ServicePointManager]::ServerCertificateValidationCallback = { $true }
}

$logFile = Join-Path $PSScriptRoot "bukti-uji-kondisi-b.txt"
$lines = @()
$lines += "=== BUKTI UJI EKSPERIMEN KONDISI B ==="
$lines += "Waktu: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
$lines += "Target: $BaseUrl"
$lines += ""

$lines += "--- 1. Cek Security Headers & E2 Admin Tanpa Token (3x) ---"
1..3 | ForEach-Object {
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl/admin/pesanan" -Method GET -UseBasicParsing
        $lines += "Percobaan $_ -> HTTP $($r.StatusCode)"
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $code = [int]$resp.StatusCode
            $xcto = $resp.Headers["X-Content-Type-Options"]
            $xfo = $resp.Headers["X-Frame-Options"]
            $xpb = $resp.Headers["X-Powered-By"]
            $lines += "Percobaan $_ -> HTTP $code | X-Content-Type-Options=$xcto | X-Frame-Options=$xfo | X-Powered-By='$xpb'"
        } else {
            $lines += "Percobaan $_ -> ERROR: $($_.Exception.Message)"
        }
    }
}

$lines += ""
$lines += "--- 2. Cek E2 Admin Token Palsu (3x) ---"
1..3 | ForEach-Object {
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl/admin/pesanan" -Method GET -Headers @{ Authorization = "Bearer token.palsu.123" } -UseBasicParsing
        $lines += "Percobaan $_ -> HTTP $($r.StatusCode)"
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $code = [int]$resp.StatusCode
            $lines += "Percobaan $_ -> HTTP $code"
        } else {
            $lines += "Percobaan $_ -> ERROR: $($_.Exception.Message)"
        }
    }
}

$lines += ""
$lines += "--- 3. Cek Rate Limiting Anti-Enumerasi GET /pesanan/{kode} (throttle:15,1) ---"
1..18 | ForEach-Object {
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl/pesanan/$KodeDummy" -Method GET -UseBasicParsing
        $lines += "Request $_ -> HTTP $($r.StatusCode)"
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $code = [int]$resp.StatusCode
            $lines += "Request $_ -> HTTP $code"
        } else {
            $lines += "Request $_ -> ERROR: $($_.Exception.Message)"
        }
    }
}

$lines | Set-Content -Path $logFile -Encoding UTF8
$lines | ForEach-Object { Write-Output $_ }
Write-Output ""
Write-Output "Log tersimpan di: $logFile"

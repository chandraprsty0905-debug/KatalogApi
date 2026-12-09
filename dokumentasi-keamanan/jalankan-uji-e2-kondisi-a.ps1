param(
    [string]$BaseUrl = "http://localhost/KatalogApi/public/api",
    [string]$KodeDummy = ""
)

$logFile = Join-Path $PSScriptRoot "bukti-e2-kondisi-a.txt"
$lines = @()
$lines += "=== BUKTI UJI EKSPERIMEN E2 (KONDISI A) ==="
$lines += "Waktu: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
$lines += "Target: $BaseUrl"
$lines += ""

$lines += "--- Skenario 1: Akses /admin/pesanan TANPA token (3x percobaan) ---"
1..3 | ForEach-Object {
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl/admin/pesanan" -Method GET -UseBasicParsing
        $lines += "Percobaan $_ -> HTTP $($r.StatusCode) | $($r.Content)"
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $code = [int]$resp.StatusCode
            $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
            $body = $reader.ReadToEnd()
            $reader.Close()
            $lines += "Percobaan $_ -> HTTP $code | $body"
        } else {
            $lines += "Percobaan $_ -> ERROR: $($_.Exception.Message)"
        }
    }
}

$lines += ""
$lines += "--- Skenario 2: Akses /admin/pesanan dengan TOKEN PALSU (3x percobaan) ---"
1..3 | ForEach-Object {
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl/admin/pesanan" -Method GET -Headers @{ Authorization = "Bearer token.palsu.123" } -UseBasicParsing
        $lines += "Percobaan $_ -> HTTP $($r.StatusCode) | $($r.Content)"
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $code = [int]$resp.StatusCode
            $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
            $body = $reader.ReadToEnd()
            $reader.Close()
            $lines += "Percobaan $_ -> HTTP $code | $body"
        } else {
            $lines += "Percobaan $_ -> ERROR: $($_.Exception.Message)"
        }
    }
}

$lines += ""
$lines += "--- Skenario 3: Uji BOLA GET /pesanan/{kode} tanpa kepemilikan (3x percobaan) ---"
if ([string]::IsNullOrWhiteSpace($KodeDummy)) {
    $lines += "LEWAT: Parameter -KodeDummy belum diisi (contoh: .\jalankan-uji-e2-kondisi-a.ps1 -KodeDummy PI-20261202-K7M2QX)"
} else {
    1..3 | ForEach-Object {
        try {
            $r = Invoke-WebRequest -Uri "$BaseUrl/pesanan/$KodeDummy" -Method GET -UseBasicParsing
            $lines += "Percobaan $_ -> HTTP $($r.StatusCode) | $($r.Content)"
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
}

$lines | Set-Content -Path $logFile -Encoding UTF8
$lines | ForEach-Object { Write-Output $_ }
Write-Output ""
Write-Output "Log tersimpan di: $logFile"

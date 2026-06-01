param()

$ErrorActionPreference = "Stop"
$pgRoot = "C:\Users\magnu\mpp-runtime\postgresql"
$pgBin = Join-Path $pgRoot "17\pgsql\bin"
$pgData = Join-Path $pgRoot "data-a3"
$pgCtl = Join-Path $pgBin "pg_ctl.exe"

if (-not (Test-Path $pgCtl) -or -not (Test-Path $pgData)) {
  throw "Portable PostgreSQL was not found at $pgRoot."
}

& $pgCtl -D $pgData stop | Out-Null
Write-Host "Portable PostgreSQL stopped." -ForegroundColor Yellow

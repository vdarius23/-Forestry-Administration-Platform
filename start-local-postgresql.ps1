param(
  [int]$Port = 5432
)

$ErrorActionPreference = "Stop"
$pgRoot = "C:\Users\magnu\mpp-runtime\postgresql"
$pgBin = Join-Path $pgRoot "17\pgsql\bin"
$pgData = Join-Path $pgRoot "data-a3"
$pgLog = Join-Path $pgRoot "postgresql-a3.log"
$pgCtl = Join-Path $pgBin "pg_ctl.exe"

if (-not (Test-Path $pgCtl) -or -not (Test-Path $pgData)) {
  throw "Portable PostgreSQL was not found at $pgRoot."
}

$alreadyRunning = [bool](Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
if ($alreadyRunning) {
  Write-Host "PostgreSQL is already running on port $Port." -ForegroundColor DarkGreen
  exit 0
}

& $pgCtl -D $pgData -l $pgLog -o ('"-p {0}"' -f $Port) start | Out-Null
Start-Sleep -Seconds 3
Write-Host "Portable PostgreSQL started on port $Port." -ForegroundColor Green

param(
  [string]$DbUrl = "jdbc:postgresql://localhost:5432/forestry_admin",
  [string]$DbUsername = "postgres",
  [string]$DbPassword = "postgres",
  [int]$Port = 8443,
  [switch]$SkipInstall,
  [switch]$BackendOnly,
  [switch]$TryDockerRedis
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$frontend = Join-Path $root "frontend"
$backend = Join-Path $root "backend"
$dist = Join-Path $frontend "dist"
$static = Join-Path $backend "src\main\resources\static"
$localPgRoot = "C:\Users\magnu\mpp-runtime\postgresql"
$localPgBin = Join-Path $localPgRoot "17\pgsql\bin"
$preferredLocalPgData = Join-Path $localPgRoot "data-final"
$legacyLocalPgData = Join-Path $localPgRoot "data-a3"
$localPgData = if (Test-Path $preferredLocalPgData) { $preferredLocalPgData } else { $legacyLocalPgData }
$localPgLog = Join-Path $localPgRoot "postgresql-final.log"

function Test-LocalPortListening {
  param([int]$LocalPort)

  return [bool](Get-NetTCPConnection -LocalPort $LocalPort -State Listen -ErrorAction SilentlyContinue)
}

function Start-PortablePostgresIfAvailable {
  if ($DbUrl -notmatch '^jdbc:postgresql://(localhost|127\.0\.0\.1):5432/') {
    return
  }

  $pgCtl = Join-Path $localPgBin "pg_ctl.exe"
  if (-not (Test-Path $pgCtl) -or -not (Test-Path $localPgData)) {
    return
  }

  if (Test-LocalPortListening -LocalPort 5432) {
    Write-Host "PostgreSQL is already listening on port 5432." -ForegroundColor DarkGreen
    return
  }

  Write-Host "Starting local portable PostgreSQL for the final app..." -ForegroundColor Yellow
  & $pgCtl -D $localPgData -l $localPgLog -o '"-p 5432"' start | Out-Null
  Start-Sleep -Seconds 3
}

Write-Host "Final forestry application startup" -ForegroundColor Green
Write-Host "Backend path: $backend"
Start-PortablePostgresIfAvailable

if ($TryDockerRedis) {
  $dockerCommand = Get-Command docker -ErrorAction SilentlyContinue
  if ($dockerCommand) {
    $containerName = "mpp-final-redis"
    $containerState = docker ps -a --filter "name=$containerName" --format "{{.Names}}" 2>$null
    if (-not $containerState) {
      Write-Host "Creating Redis container $containerName on port 6379..." -ForegroundColor Yellow
      docker run -d --name $containerName -p 6379:6379 redis:7-alpine | Out-Null
    } else {
      $runningState = docker ps --filter "name=$containerName" --format "{{.Names}}" 2>$null
      if (-not $runningState) {
        Write-Host "Starting existing Redis container $containerName..." -ForegroundColor Yellow
        docker start $containerName | Out-Null
      }
    }
  } else {
    Write-Warning "Docker was not found. The global chat will fall back to in-memory storage if Redis is unavailable."
  }
}

if (-not $BackendOnly) {
  Push-Location $frontend
  try {
    if (-not $SkipInstall -or -not (Test-Path (Join-Path $frontend "node_modules"))) {
      npm install
    }

    npm run build
  } finally {
    Pop-Location
  }

  if (-not (Test-Path $static)) {
    New-Item -ItemType Directory -Path $static | Out-Null
  }

  Get-ChildItem -Force $static | Remove-Item -Recurse -Force
  Copy-Item (Join-Path $dist "*") $static -Recurse -Force
}

$env:DB_URL = $DbUrl
$env:DB_USERNAME = $DbUsername
$env:DB_PASSWORD = $DbPassword
$env:SERVER_PORT = [string]$Port
$env:CORS_ALLOWED_ORIGIN_PATTERNS = "https://localhost:*,https://127.0.0.1:*,https://*:*,http://localhost:*,http://127.0.0.1:*,http://*:*"

Push-Location $backend
try {
  mvn -Pfinal-run spring-boot:run "-Dspring-boot.run.profiles=final"
} finally {
  Pop-Location
}

param(
  [int]$Port = 8443,
  [switch]$SkipInstall
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$frontend = Join-Path $root "frontend"
$logDir = Join-Path $root "run-logs"
$runStamp = Get-Date -Format "yyyyMMdd-HHmmss"
$stdoutLog = Join-Path $logDir "final-e2e-server-$runStamp.out"
$stderrLog = Join-Path $logDir "final-e2e-server-$runStamp.err"
$startedServer = $false
$serverProcess = $null
$existingPortOwners = @()

function Test-FinalAppPort {
  param([int]$TargetPort)

  try {
    $client = New-Object System.Net.Sockets.TcpClient
    $async = $client.BeginConnect("127.0.0.1", $TargetPort, $null, $null)
    if (-not $async.AsyncWaitHandle.WaitOne(1000, $false)) {
      $client.Close()
      return $false
    }

    $client.EndConnect($async)
    $client.Close()
    return $true
  } catch {
    return $false
  }
}

function Wait-FinalAppServer {
  param(
    [int]$TargetPort,
    [int]$TimeoutSeconds = 420
  )

  $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
  while ((Get-Date) -lt $deadline) {
    if (Test-FinalAppPort -TargetPort $TargetPort) {
      return
    }
    Start-Sleep -Seconds 2
  }

  throw "The final app server did not open port $TargetPort within $TimeoutSeconds seconds."
}

function Get-PortOwners {
  param([int]$TargetPort)

  $connections = Get-NetTCPConnection -LocalPort $TargetPort -State Listen -ErrorAction SilentlyContinue
  if (-not $connections) {
    return @()
  }

  return @($connections | Select-Object -ExpandProperty OwningProcess -Unique)
}

try {
  $existingPortOwners = Get-PortOwners -TargetPort $Port
  if (-not (Test-FinalAppPort -TargetPort $Port)) {
    if (-not (Test-Path $logDir)) {
      New-Item -ItemType Directory -Path $logDir | Out-Null
    }

    $startArgs = @(
      "-ExecutionPolicy",
      "Bypass",
      "-File",
      (Join-Path $root "start-final-app.ps1"),
      "-Port",
      [string]$Port
    )

    if ($SkipInstall) {
      $startArgs += "-SkipInstall"
    }

    $serverProcess = Start-Process `
      -FilePath "powershell.exe" `
      -ArgumentList $startArgs `
      -WorkingDirectory $root `
      -RedirectStandardOutput $stdoutLog `
      -RedirectStandardError $stderrLog `
      -WindowStyle Hidden `
      -PassThru

    $startedServer = $true
    Wait-FinalAppServer -TargetPort $Port
  }

  Push-Location $frontend
  try {
    $env:PLAYWRIGHT_SKIP_WEBSERVER = "1"
    cmd /c npm run test:e2e:runner
    if ($LASTEXITCODE -ne 0) {
      exit $LASTEXITCODE
    }
  } finally {
    Remove-Item Env:PLAYWRIGHT_SKIP_WEBSERVER -ErrorAction SilentlyContinue
    Pop-Location
  }
} finally {
  if ($startedServer -and $serverProcess -and -not $serverProcess.HasExited) {
    Stop-Process -Id $serverProcess.Id -Force
  }

  if ($startedServer) {
    $currentPortOwners = Get-PortOwners -TargetPort $Port
    foreach ($owner in $currentPortOwners) {
      if ($existingPortOwners -notcontains $owner) {
        Stop-Process -Id $owner -Force -ErrorAction SilentlyContinue
      }
    }
  }
}

#Requires -Version 5.1
<#
.SYNOPSIS
  Starts AutoDeals backend (Spring Boot) and frontend (Angular) together.

.DESCRIPTION
  Builds/installs the Java API if needed, launches both processes, waits until
  each is ready, then prints the URLs. Press Ctrl+C to stop processes started
  by this script.

.EXAMPLE
  .\start-autodeals.ps1
#>

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $Root "backend"
$FrontendDir = Join-Path $Root "frontend"
$LogDir = Join-Path $Root ".run-logs"
$BackendLog = Join-Path $LogDir "backend.log"
$BackendErrLog = Join-Path $LogDir "backend.err.log"
$FrontendLog = Join-Path $LogDir "frontend.log"
$FrontendErrLog = Join-Path $LogDir "frontend.err.log"

$BackendUrl = "http://localhost:8080"
$FrontendUrl = "http://localhost:4200"
$BackendReadyPath = "$BackendUrl/api/catalog/makes"
$FrontendReadyPath = $FrontendUrl

$script:BackendProc = $null
$script:FrontendProc = $null

function Write-Step([string]$Message) {
    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Write-Ok([string]$Message) {
    Write-Host "    OK  $Message" -ForegroundColor Green
}

function Test-HttpOk([string]$Url, [int[]]$AcceptStatuses = @(200)) {
    try {
        $resp = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 3
        return $AcceptStatuses -contains [int]$resp.StatusCode
    } catch {
        return $false
    }
}

function Test-FrontendBuildFailed {
    foreach ($log in @($FrontendErrLog, $FrontendLog)) {
        if (-not (Test-Path $log)) { continue }
        $hit = Select-String -Path $log -Pattern "Application bundle generation failed|TS2307:|Could not resolve" -SimpleMatch:$false -ErrorAction SilentlyContinue |
            Select-Object -First 1
        if ($hit) { return $true }
    }
    return $false
}

function Wait-UntilReady {
    param(
        [string]$Name,
        [string]$Url,
        [int]$TimeoutSeconds = 180,
        [scriptblock]$IsReady,
        [scriptblock]$OnTick = $null
    )

    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    Write-Host "    Waiting for $Name ($Url)..." -ForegroundColor DarkGray

    while ((Get-Date) -lt $deadline) {
        if ($null -ne $OnTick) {
            $earlyFail = & $OnTick
            if ($earlyFail) {
                Write-Host "    FAIL $Name reported a startup/build error" -ForegroundColor Red
                Write-Host "    See logs in $LogDir" -ForegroundColor Red
                return $false
            }
        }
        try {
            if (& $IsReady) {
                Write-Ok "$Name is ready"
                return $true
            }
        } catch {
            # keep polling
        }
        Start-Sleep -Seconds 2
    }

    Write-Host "    FAIL $Name did not become ready within ${TimeoutSeconds}s" -ForegroundColor Red
    Write-Host "    See logs in $LogDir" -ForegroundColor Red
    return $false
}

function Stop-ProcessTree([int]$RootId) {
    $tree = @($RootId)
    $pending = @($RootId)
    while ($pending.Count -gt 0) {
        $current = $pending[0]
        $pending = @($pending | Select-Object -Skip 1)
        Get-CimInstance Win32_Process -Filter "ParentProcessId=$current" -ErrorAction SilentlyContinue |
            ForEach-Object {
                $tree += $_.ProcessId
                $pending += $_.ProcessId
            }
    }
    foreach ($processId in ($tree | Select-Object -Unique | Sort-Object -Descending)) {
        Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
    }
}

function Stop-ManagedProcesses {
    Write-Host ""
    Write-Step "Stopping AutoDeals processes started by this script..."

    foreach ($proc in @($script:FrontendProc, $script:BackendProc)) {
        if ($null -eq $proc) { continue }
        try {
            Stop-ProcessTree -RootId $proc.Id
        } catch {
            # ignore
        }
    }

    Write-Ok "Stopped"
}

function Assert-Tools {
    Write-Step "Checking tools"
    foreach ($cmd in @("java", "mvn", "node", "npm")) {
        if (-not (Get-Command $cmd -ErrorAction SilentlyContinue)) {
            throw "Required tool not found on PATH: $cmd"
        }
        Write-Ok $cmd
    }
}

# --- main ---
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null

Write-Host ""
Write-Host "  AutoDeals launcher" -ForegroundColor White
Write-Host "  ------------------" -ForegroundColor DarkGray

Assert-Tools

$backendAlreadyUp = Test-HttpOk $BackendReadyPath
$frontendAlreadyUp = Test-HttpOk $FrontendReadyPath

if (-not $backendAlreadyUp) {
    Write-Step "Installing backend modules (skip tests)"
    Push-Location $BackendDir
    try {
        & mvn -q install "-DskipTests"
        if ($LASTEXITCODE -ne 0) { throw "mvn install failed with exit code $LASTEXITCODE" }
        Write-Ok "Backend modules installed"
    } finally {
        Pop-Location
    }
} else {
    Write-Ok "Backend already responding on :8080 — will reuse it"
}

if (-not $frontendAlreadyUp) {
    if (-not (Test-Path (Join-Path $FrontendDir "node_modules"))) {
        Write-Step "Installing frontend dependencies"
        Push-Location $FrontendDir
        try {
            & npm install --legacy-peer-deps
            if ($LASTEXITCODE -ne 0) { throw "npm install failed with exit code $LASTEXITCODE" }
            Write-Ok "Frontend dependencies installed"
        } finally {
            Pop-Location
        }
    }
} else {
    Write-Ok "Frontend already responding on :4200 — will reuse it"
}

Remove-Item $BackendLog, $BackendErrLog, $FrontendLog, $FrontendErrLog -ErrorAction SilentlyContinue

if (-not $backendAlreadyUp) {
    Write-Step "Starting backend (Spring Boot on :8080)"
    $backendCmd = "cd /d `"$BackendDir`" && mvn -pl autodeals-api spring-boot:run -Dspring-boot.run.profiles=local -Dspring-boot.run.mainClass=com.autodeals.api.AutoDealsApplication > `"$BackendLog`" 2> `"$BackendErrLog`""
    $script:BackendProc = Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/c $backendCmd" `
        -PassThru `
        -WindowStyle Hidden
    Write-Ok "Backend PID $($script:BackendProc.Id)  log: $BackendLog"
}

if (-not $frontendAlreadyUp) {
    Write-Step "Starting frontend (Angular on :4200)"
    # Bind to localhost (not 0.0.0.0) — Angular 20 rejects Host: localhost when allowedHosts is empty / mismatched
    $frontendCmd = "cd /d `"$FrontendDir`" && npm start > `"$FrontendLog`" 2> `"$FrontendErrLog`""
    $script:FrontendProc = Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/c $frontendCmd" `
        -PassThru `
        -WindowStyle Hidden
    Write-Ok "Frontend PID $($script:FrontendProc.Id)  log: $FrontendLog"
}

try {
    $backendReady = Wait-UntilReady -Name "Backend" -Url $BackendReadyPath -TimeoutSeconds 240 -IsReady {
        return Test-HttpOk $BackendReadyPath -AcceptStatuses @(200)
    }

    $frontendReady = Wait-UntilReady -Name "Frontend" -Url $FrontendReadyPath -TimeoutSeconds 180 -IsReady {
        return Test-HttpOk $FrontendReadyPath -AcceptStatuses @(200)
    } -OnTick {
        return Test-FrontendBuildFailed
    }

    if (-not ($backendReady -and $frontendReady)) {
        if (Test-Path $FrontendErrLog) {
            $hint = Select-String -Path $FrontendErrLog -Pattern "Host .* is not allowed|EADDRINUSE|Error:" -SimpleMatch:$false |
                Select-Object -First 3
            if ($hint) {
                Write-Host ""
                Write-Host "  Frontend log hints:" -ForegroundColor Yellow
                $hint | ForEach-Object { Write-Host "    $($_.Line.Trim())" -ForegroundColor Yellow }
            }
        }
        throw "One or more services failed to start. Check logs in $LogDir"
    }

    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  AutoDeals is running" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  Frontend : $FrontendUrl" -ForegroundColor White
    Write-Host "  Backend  : $BackendUrl" -ForegroundColor White
    Write-Host "  Swagger  : $BackendUrl/swagger-ui.html" -ForegroundColor White
    Write-Host "  Logs     : $LogDir" -ForegroundColor DarkGray
    Write-Host ""
    Write-Host "  Demo logins:" -ForegroundColor DarkGray
    Write-Host "    admin@autodeals.com     / Admin123!" -ForegroundColor DarkGray
    Write-Host "    reviewer@autodeals.com  / Reviewer123!" -ForegroundColor DarkGray
    Write-Host "    dealer@autodeals.com    / Dealer123!" -ForegroundColor DarkGray
    Write-Host "    buyer@autodeals.com     / Buyer123!" -ForegroundColor DarkGray
    Write-Host ""
    Write-Host "  Press Ctrl+C to stop services started by this script." -ForegroundColor Yellow
    Write-Host ""

    while ($true) {
        if ($null -ne $script:BackendProc -and $script:BackendProc.HasExited) {
            throw "Backend process exited unexpectedly (code $($script:BackendProc.ExitCode)). See $BackendLog / $BackendErrLog"
        }
        if ($null -ne $script:FrontendProc -and $script:FrontendProc.HasExited) {
            throw "Frontend process exited unexpectedly (code $($script:FrontendProc.ExitCode)). See $FrontendLog / $FrontendErrLog"
        }
        Start-Sleep -Seconds 3
    }
} finally {
    Stop-ManagedProcesses
}

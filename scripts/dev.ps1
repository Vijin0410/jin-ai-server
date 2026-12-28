#Requires -Version 5.1
param(
    [ValidateSet('start', 'stop', 'check')][string]$Action = 'start',
    [switch]$WithDependencies
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$state = Join-Path $root '.local'
New-Item -ItemType Directory -Force -Path $state | Out-Null
$ports = [ordered]@{ runtime = 8092; admin = 8091; gateway = 8090 }

function Get-JinProcess([string]$name) {
    $file = Join-Path $state "$name.pid"
    if (!(Test-Path -LiteralPath $file)) { return }
    $idValue = [int](Get-Content -LiteralPath $file -Raw)
    $proc = Get-CimInstance Win32_Process -Filter "ProcessId=$idValue"
    if ($proc -and $proc.Name -eq 'java.exe' -and $proc.CommandLine.Contains("$root\jin-ai-$name\target\jin-ai-$name-")) {
        return $proc
    }
}

function Test-JinPort([int]$port) {
    $tcp = New-Object System.Net.Sockets.TcpClient
    try { $tcp.Connect('127.0.0.1', $port); return $true }
    catch { return $false }
    finally { $tcp.Dispose() }
}

function Invoke-JinDependencies([string]$operation) {
    # A local native setup is opt-in and points only to this workspace's data directory.
    $native = Join-Path $state 'native.json'
    if (!(Test-Path -LiteralPath $native)) {
        if ($operation -eq 'start') { docker compose --project-directory $root up -d --wait }
        else { docker compose --project-directory $root stop }
        if ($LASTEXITCODE) { throw 'Docker Compose failed.' }
        return
    }
    $bin = Get-Content -LiteralPath $native -Raw | ConvertFrom-Json
    $pg = Join-Path $bin.postgres 'pg_ctl.exe'
    $data = Join-Path $state 'pg'
    $redis = Join-Path $bin.redis 'redis-server.exe'
    $pidFile = Join-Path $state 'redis.pid'
    if ($operation -eq 'stop') {
        if (Test-Path -LiteralPath $pidFile) {
            $redisId = [int](Get-Content -LiteralPath $pidFile -Raw)
            $localRedis = Get-CimInstance Win32_Process -Filter "ProcessId=$redisId"
            if ($localRedis -and $localRedis.ExecutablePath -eq $redis -and $localRedis.CommandLine.Contains('--port 16379')) {
                & (Join-Path $bin.redis 'redis-cli.exe') -h 127.0.0.1 -p 16379 shutdown
                if ($LASTEXITCODE) { throw 'Local Redis shutdown failed.' }
            }
        }
        if (Test-Path -LiteralPath "$data\postmaster.pid") {
            & $pg -D $data -m fast -w stop
            if ($LASTEXITCODE) { throw 'Local PostgreSQL shutdown failed.' }
        }
        return
    }
    if (!(Test-Path -LiteralPath "$data\PG_VERSION")) { throw 'Missing local PostgreSQL data. See README.' }
    if (!(Test-JinPort 15432)) {
        $pgProc = Start-Process -FilePath $pg -ArgumentList ('start -D "{0}" -l "{1}\pg.log" -o "-h 127.0.0.1 -p 15432" -w' -f $data,$state) -WindowStyle Hidden -PassThru
        if (!$pgProc.WaitForExit(45000) -or $pgProc.ExitCode -ne 0) { throw 'Local PostgreSQL failed to start.' }
    }
    & $pg -D $data status | Out-Null
    if ($LASTEXITCODE) { throw 'Port 15432 belongs to another service.' }
    if (!(Test-JinPort 16379)) {
        $proc = Start-Process -FilePath $redis -ArgumentList '--bind 127.0.0.1 --port 16379 --maxmemory 96mb' -WorkingDirectory $state -RedirectStandardOutput "$state\redis.log" -RedirectStandardError "$state\redis.err" -WindowStyle Hidden -PassThru
        Set-Content -LiteralPath $pidFile -Value $proc.Id
        Start-Sleep -Seconds 1
    }
    if (!(Test-Path -LiteralPath $pidFile) -or !(Test-JinPort 16379)) { throw 'Local Redis is unavailable.' }
    $redisId = [int](Get-Content -LiteralPath $pidFile -Raw)
    $localRedis = Get-CimInstance Win32_Process -Filter "ProcessId=$redisId"
    if (!$localRedis -or $localRedis.ExecutablePath -ne $redis -or !$localRedis.CommandLine.Contains('--port 16379')) {
        throw 'Port 16379 belongs to another service.'
    }
}

if ($Action -eq 'stop') {
    foreach ($name in 'gateway','admin','runtime') {
        $process = Get-JinProcess $name
        if ($process) {
            Stop-Process -Id $process.ProcessId
            Wait-Process -Id $process.ProcessId -Timeout 15 -ErrorAction SilentlyContinue
            Remove-Item -LiteralPath "$state\$name.pid"
            Write-Host "Stopped jin-ai-$name"
        }
    }
    if ($WithDependencies) { Invoke-JinDependencies stop }
    return
}

if ($Action -eq 'start') {
    $config = @{}
    if (Test-Path -LiteralPath "$root\.env") {
        foreach ($line in Get-Content -LiteralPath "$root\.env" -Encoding UTF8) {
            if ($line -match '^(JWT_SECRET|DB_PASSWORD|DEFAULT_USER_PASSWORD|ADMIN_INITIAL_PASSWORD)=(.+)$') {
                $config[$Matches[1]] = $Matches[2]
            }
        }
    }
    foreach ($key in 'JWT_SECRET','DB_PASSWORD','DEFAULT_USER_PASSWORD','ADMIN_INITIAL_PASSWORD') {
        $value = [Environment]::GetEnvironmentVariable($key)
        if ($value) { $config[$key] = $value }
        if (!$config[$key]) { throw "Missing $key, see .env.example." }
    }
    if ($config.JWT_SECRET.Length -lt 32 -or $config.ADMIN_INITIAL_PASSWORD.Length -lt 12) { throw 'Check secret lengths in .env.example.' }
    if ($WithDependencies) { Invoke-JinDependencies start }
    foreach ($name in $ports.Keys) {
        if (Get-JinProcess $name) { continue }
        if (Test-JinPort $ports[$name]) { throw "Port $($ports[$name]) is busy." }
        $jar = @(Get-ChildItem -Path "$root\jin-ai-$name\target\jin-ai-$name-*.jar" -File)
        if ($jar.Count -ne 1) { throw 'Run mvn clean verify -Pweb first.' }
        $saved = @{}
        try {
            if ($name -eq 'admin') {
                foreach ($key in $config.Keys) {
                    $saved[$key] = [Environment]::GetEnvironmentVariable($key)
                    [Environment]::SetEnvironmentVariable($key, $config[$key], 'Process')
                }
            }
            $proc = Start-Process -FilePath 'java.exe' -ArgumentList ('-Dfile.encoding=UTF-8 -Xmx384m -jar "{0}"' -f $jar[0].FullName) -WorkingDirectory $root -RedirectStandardOutput "$state\$name.log" -RedirectStandardError "$state\$name.err" -WindowStyle Hidden -PassThru
            Set-Content -LiteralPath "$state\$name.pid" -Value $proc.Id
            Write-Host "Started jin-ai-$name (PID $($proc.Id))"
        } finally {
            foreach ($key in $saved.Keys) { [Environment]::SetEnvironmentVariable($key, $saved[$key], 'Process') }
        }
    }
}

foreach ($name in $ports.Keys) {
    $endpoint = "http://127.0.0.1:$($ports[$name])/actuator/health"
    $deadline = (Get-Date).AddSeconds(90)
    do {
        $healthy = $false
        try { $healthy = (Invoke-RestMethod -Uri $endpoint -TimeoutSec 3).status -eq 'UP' } catch {}
        if ($healthy -or $Action -eq 'check') { break }
        Start-Sleep -Seconds 1
    } while ((Get-Date) -lt $deadline)
    if (!$healthy) { throw "Check $endpoint and $state\$name.log" }
    Write-Host "$name UP"
}
Write-Host 'Console http://127.0.0.1:8090/login'

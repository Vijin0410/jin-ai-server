#Requires -Version 5.1
param(
    [ValidateSet('start', 'stop', 'check')][string]$Action = 'start',
    [switch]$WithDependencies,
    [switch]$Nacos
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

function Import-JinSettings([string]$path, [string[]]$keys) {
    $values = @{}
    if (Test-Path -LiteralPath $path) {
        foreach ($line in Get-Content -LiteralPath $path -Encoding UTF8) {
            if ($line -match '^([A-Z0-9_]+)=(.*)$' -and $keys -contains $Matches[1]) {
                $values[$Matches[1]] = $Matches[2]
            }
        }
    }
    foreach ($key in $keys) {
        $value = [Environment]::GetEnvironmentVariable($key)
        if ($value) { $values[$key] = $value }
    }
    return $values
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
    if ($WithDependencies) { Write-Host 'Shared PostgreSQL, Redis, MinIO and Nacos remain running.' }
    return
}

if ($Action -eq 'start') {
    $config = Import-JinSettings "$root\.env" @(
        'JWT_SECRET','DB_PASSWORD','DEFAULT_USER_PASSWORD','ADMIN_INITIAL_PASSWORD',
        'DB_URL','DB_USERNAME','REDIS_HOST','REDIS_PORT','REDIS_DATABASE','REDIS_PASSWORD',
        'MINIO_ENABLED','MINIO_ENDPOINT','MINIO_BUCKET','MINIO_ACCESS_KEY','MINIO_SECRET_KEY'
    )
    $registry = @{}
    if ($Nacos) {
        $registry = Import-JinSettings "$root\.env.nacos" @(
            'NACOS_USERNAME','NACOS_PASSWORD','NACOS_SERVER_ADDR','NACOS_NAMESPACE','NACOS_REGISTER_IP'
        )
        foreach ($key in 'NACOS_USERNAME','NACOS_PASSWORD','NACOS_NAMESPACE') {
            if (!$registry[$key]) { throw "Missing $key. See docs/deployment/nacos-deployment.md." }
        }
        $registry.SPRING_PROFILES_ACTIVE = 'nacos'
    }
    foreach ($key in 'JWT_SECRET','DB_PASSWORD','DEFAULT_USER_PASSWORD','ADMIN_INITIAL_PASSWORD') {
        $value = [Environment]::GetEnvironmentVariable($key)
        if ($value) { $config[$key] = $value }
        if (!$config[$key]) { throw "Missing $key, see .env.example." }
    }
    if ($config.JWT_SECRET.Length -lt 32 -or $config.ADMIN_INITIAL_PASSWORD.Length -lt 12) { throw 'Check secret lengths in .env.example.' }
    if ($WithDependencies) { Write-Host 'Using existing data services. This script never starts or stops shared dependencies.' }
    foreach ($name in $ports.Keys) {
        if (Get-JinProcess $name) {
            $modeFile = "$state\$name.mode"
            $previousNacos = (Test-Path -LiteralPath $modeFile) -and ((Get-Content $modeFile -Raw).Trim() -eq 'nacos')
            if ($previousNacos -ne $Nacos.IsPresent) { throw 'Stop the Java services before switching profile.' }
            continue
        }
        if (Test-JinPort $ports[$name]) { throw "Port $($ports[$name]) is busy." }
        $jar = @(Get-ChildItem -Path "$root\jin-ai-$name\target\jin-ai-$name-*.jar" -File)
        if ($jar.Count -ne 1) { throw 'Run mvn clean verify -Pweb first.' }
        $saved = @{}
        try {
            $serviceConfig = $registry.Clone()
            if ($name -eq 'admin') {
                foreach ($key in $config.Keys) { $serviceConfig[$key] = $config[$key] }
            }
            foreach ($key in $serviceConfig.Keys) {
                $saved[$key] = [Environment]::GetEnvironmentVariable($key)
                [Environment]::SetEnvironmentVariable($key, $serviceConfig[$key], 'Process')
            }
            $proc = Start-Process -FilePath 'java.exe' -ArgumentList ('-Dfile.encoding=UTF-8 -Xmx384m -jar "{0}"' -f $jar[0].FullName) -WorkingDirectory $root -RedirectStandardOutput "$state\$name.log" -RedirectStandardError "$state\$name.err" -WindowStyle Hidden -PassThru
            Set-Content -LiteralPath "$state\$name.pid" -Value $proc.Id
            $profileName = if ($Nacos) { 'nacos' } else { 'direct' }
            Set-Content -LiteralPath "$state\$name.mode" -Value $profileName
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

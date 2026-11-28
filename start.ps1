$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) { throw 'Install Docker Desktop and start it first' }
# Docker sometimes writes harmless WSL warnings to stderr. Check exit code instead.
$previousPreference = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
docker version --format '{{.Server.Version}}' 2>$null | Out-Null
$engineExit = $LASTEXITCODE
$ErrorActionPreference = $previousPreference
if ($engineExit -ne 0) { throw 'Open Docker Desktop and wait for the engine to start' }
if (-not (Test-Path .env)) {
    $db = [guid]::NewGuid().ToString('N')
    $manager = [guid]::NewGuid().ToString('N')
    $resident = [guid]::NewGuid().ToString('N')
    @("DB_PASSWORD=$db", "DEMO_MANAGER_PASSWORD=$manager", "DEMO_RESIDENT_PASSWORD=$resident") | Set-Content -Encoding ascii .env
}
docker compose up --build -d
if ($LASTEXITCODE -ne 0) { throw 'Build failed. Read the error above' }
$portSetting = Get-Content .env | Where-Object { $_ -match '^APP_PORT=' } | Select-Object -First 1
$port = if ($env:APP_PORT) { $env:APP_PORT } elseif ($portSetting) { ($portSetting -split '=', 2)[1] } else { '8090' }
Write-Host "Website: http://localhost:$port"
Write-Host 'Manager: manager@example.test'
Write-Host 'Resident: resident@example.test'
Get-Content .env | Where-Object { $_ -like 'DEMO_*' }
Write-Host 'The server may take a moment to start. Check docker compose logs -f app'

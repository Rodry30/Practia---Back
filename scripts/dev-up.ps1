$ErrorActionPreference = 'Stop'
Push-Location (Split-Path -Parent $PSScriptRoot)
try {
    if (!(Test-Path -LiteralPath '.env')) { & "$PSScriptRoot/setup-env.ps1" }
    docker compose up -d --build
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo levantar Practia.' }
} finally { Pop-Location }

$ErrorActionPreference = 'Stop'
Push-Location (Split-Path -Parent $PSScriptRoot)
try { docker compose down; if ($LASTEXITCODE -ne 0) { throw 'No se pudo detener Practia.' } } finally { Pop-Location }

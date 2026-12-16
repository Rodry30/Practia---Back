[CmdletBinding()]
param(
    [string]$Usuarios = '',
    [switch]$Validar
)
$ErrorActionPreference = 'Stop'
$practiaRoot = Split-Path -Parent $PSScriptRoot
$practiaSql = Join-Path $practiaRoot 'infrastructure/postgres/seeds/usuarios-iniciales.sql'
if ([string]::IsNullOrWhiteSpace($Usuarios)) {
    $Usuarios = Join-Path $practiaRoot 'infrastructure/postgres/seeds/usuarios-actuales.local.json'
}
if (!(Test-Path -LiteralPath $Usuarios)) { throw 'No se encontró el listado de usuarios. Indica su ruta con -Usuarios.' }
$practiaJson = [System.IO.File]::ReadAllText((Resolve-Path -LiteralPath $Usuarios))
$practiaListado = $practiaJson | ConvertFrom-Json
if (!$practiaListado.usuarios -or @($practiaListado.usuarios).Count -eq 0) { throw 'El archivo debe contener la lista usuarios.' }

$practiaPassword = [Environment]::GetEnvironmentVariable('DEMO_PASSWORD')
if ([string]::IsNullOrWhiteSpace($practiaPassword)) {
    $practiaEnv = Join-Path $practiaRoot '.env'
    if (!(Test-Path -LiteralPath $practiaEnv)) { throw 'Configura DEMO_PASSWORD en .env o en el entorno.' }
    foreach ($practiaLine in [System.IO.File]::ReadAllLines($practiaEnv)) {
        if ($practiaLine -match '^\s*DEMO_PASSWORD\s*=(.*)$') {
            $practiaPassword = $Matches[1].Trim()
            if ($practiaPassword.Length -ge 2) {
                $practiaFirst = $practiaPassword.Substring(0,1)
                $practiaLast = $practiaPassword.Substring($practiaPassword.Length-1,1)
                if (($practiaFirst -eq '"' -and $practiaLast -eq '"') -or ($practiaFirst -eq "'" -and $practiaLast -eq "'")) {
                    $practiaPassword = $practiaPassword.Substring(1,$practiaPassword.Length-2)
                }
            }
        }
    }
}
$practiaUtf8 = [System.Text.UTF8Encoding]::new($false)
if ([string]::IsNullOrWhiteSpace($practiaPassword) -or $practiaPassword.Length -lt 12 -or $practiaUtf8.GetByteCount($practiaPassword) -gt 72 -or $practiaPassword -match '[\x00-\x1F\x7F]') {
    throw 'DEMO_PASSWORD debe tener al menos 12 caracteres y hasta 72 bytes, sin saltos de línea ni caracteres de control.'
}
$practiaBase64 = [Convert]::ToBase64String($practiaUtf8.GetBytes($practiaJson))
$practiaModo = if ($Validar) { 'true' } else { 'false' }
$practiaPayload = $practiaPassword + "`n" + '\set usuarios_b64 ' + $practiaBase64 + "`n" + '\set validar ' + $practiaModo + "`n" + [System.IO.File]::ReadAllText($practiaSql)
$practiaCommand = 'IFS= read -r PRACTIA_SEED_PASSWORD; export PRACTIA_SEED_PASSWORD; exec psql -X -U "$POSTGRES_USER" -d identidad_db -v ON_ERROR_STOP=1'
$practiaEncodingAnterior = $OutputEncoding
Push-Location $practiaRoot
try {
    docker compose up -d postgres
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo iniciar PostgreSQL.' }
    $practiaListo = $false
    for ($practiaIntento=0; $practiaIntento -lt 30; $practiaIntento++) {
        docker compose exec -T postgres pg_isready -U practia_admin -d identidad_db *> $null
        if ($LASTEXITCODE -eq 0) { $practiaListo=$true; break }
        Start-Sleep -Milliseconds 500
    }
    if (!$practiaListo) { throw 'PostgreSQL no quedó disponible.' }
    $OutputEncoding = $practiaUtf8
    Write-Host ('Procesando '+@($practiaListado.usuarios).Count+' cuentas. Modo: '+$(if($Validar){'validación sin cambios reales'}else{'carga inicial y restablecimiento de acceso'}))
    $practiaPayload | docker compose exec -T postgres sh -c $practiaCommand
    if ($LASTEXITCODE -ne 0) { throw 'La carga no terminó. La transacción se revirtió; revisa el mensaje anterior.' }
} finally {
    $OutputEncoding = $practiaEncodingAnterior
    $practiaPassword = $null
    $practiaPayload = $null
    Pop-Location
}

$ErrorActionPreference = 'Stop'
$practiaRoot = Split-Path -Parent $PSScriptRoot
$practiaEnv = Join-Path $practiaRoot '.env'
if (Test-Path -LiteralPath $practiaEnv) { throw 'Ya existe .env; no se sobrescribirá.' }
$practiaText = Get-Content -LiteralPath (Join-Path $practiaRoot '.env.example') -Raw
$practiaKeys = @('POSTGRES_PASSWORD','IDENTIDAD_DB_PASSWORD','EXPEDIENTES_DB_PASSWORD','EVALUACION_DB_PASSWORD','NOTIFICACIONES_DB_PASSWORD','ASISTENCIA_IA_DB_PASSWORD','RABBITMQ_PASSWORD','DEMO_PASSWORD')
foreach ($practiaKey in $practiaKeys) {
    $practiaBytes = New-Object byte[] 32
    $practiaRng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $practiaRng.GetBytes($practiaBytes) } finally { $practiaRng.Dispose() }
    $practiaSecret = [Convert]::ToBase64String($practiaBytes).TrimEnd('=').Replace('+','-').Replace('/','_')
    $practiaText = $practiaText.Replace("CHANGE_ME_$practiaKey", $practiaSecret)
}
[System.IO.File]::WriteAllText($practiaEnv,$practiaText,(New-Object System.Text.UTF8Encoding($false)))
Write-Host '.env creado con credenciales aleatorias. No subir a Git.'

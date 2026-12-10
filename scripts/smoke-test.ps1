param([string]$ApiBaseUrl='http://localhost:8080')
$ErrorActionPreference = 'Stop'
$practiaRoot = Split-Path -Parent $PSScriptRoot
$practiaPasswordLine = Get-Content -LiteralPath (Join-Path $practiaRoot '.env') | Where-Object { $_ -match '^DEMO_PASSWORD=' } | Select-Object -First 1
if (!$practiaPasswordLine) { throw 'Falta DEMO_PASSWORD en .env.' }
$practiaPassword = $practiaPasswordLine.Substring('DEMO_PASSWORD='.Length)
$practiaHealth = Invoke-RestMethod "$ApiBaseUrl/actuator/health"
if ($practiaHealth.status -ne 'UP') { throw 'Gateway sin salud UP.' }
$practiaBody = @{email='estudiante@practia.local';password=$practiaPassword} | ConvertTo-Json
$practiaSession = Invoke-RestMethod "$ApiBaseUrl/api/auth/login" -Method Post -ContentType 'application/json' -Body $practiaBody
$practiaHeaders = @{Authorization="Bearer $($practiaSession.accessToken)"}
$practiaMe = Invoke-RestMethod "$ApiBaseUrl/api/auth/me" -Headers $practiaHeaders
if ($practiaMe.roles -notcontains 'ESTUDIANTE') { throw 'Rol inesperado.' }
foreach ($practiaModule in @('identidad','expedientes','evaluacion','notificaciones')) {
    $practiaStatus = Invoke-RestMethod "$ApiBaseUrl/api/$practiaModule/estado" -Headers $practiaHeaders
    if ($practiaStatus.estado -ne 'BASE_DISPONIBLE') { throw "Fallo en $practiaModule" }
}
Write-Host 'Salud, login, JWT y rutas del Gateway verificados.'

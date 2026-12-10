# Script PowerShell para desplegar cafeteria-app.war en Payara 6
$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

$warPath = Join-Path (Resolve-Path "..") "target\cafeteria-app.war"
if (-not (Test-Path $warPath)) {
    Write-Error "No existe $warPath. Ejecuta primero: mvn clean verify"
}

$envVars = @{}
$envFile = if (Test-Path ".env") { ".env" } else { ".env.example" }
Get-Content $envFile | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
        $envVars[$matches[1].Trim()] = $matches[2].Trim()
    }
}

$adminUser = if ($envVars["PAYARA_ADMIN_USER"]) { $envVars["PAYARA_ADMIN_USER"] } else { "admin" }
$adminPass = if ($envVars["PAYARA_ADMIN_PASSWORD"]) { $envVars["PAYARA_ADMIN_PASSWORD"] } else { "admin" }
$httpPort = if ($envVars["PAYARA_HTTP_PORT"]) { $envVars["PAYARA_HTTP_PORT"] } else { "8085" }
$asadmin = "/opt/payara/appserver/bin/asadmin"
$passFile = "/tmp/cafeteria-asadmin-pass"

function Write-PassFile($password) {
    docker compose exec -T payara sh -c "umask 077; printf 'AS_ADMIN_PASSWORD=%s\n' '$password' > $passFile"
}

$prevPref = $ErrorActionPreference
$ErrorActionPreference = "Continue"

$activePassFile = $null
docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile /opt/payara/passwordFile list-applications 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    $activePassFile = "/opt/payara/passwordFile"
} else {
    Write-PassFile $adminPass
    docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $passFile list-applications 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        $activePassFile = $passFile
    } else {
        Write-PassFile "admin"
        docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $passFile list-applications 2>&1 | Out-Null
        if ($LASTEXITCODE -eq 0) {
            $activePassFile = $passFile
        }
    }
}
$ErrorActionPreference = $prevPref

if (-not $activePassFile) {
    Write-Error "No fue posible autenticarse en Payara como usuario '$adminUser'."
}

Write-Host "Desplegando cafeteria-app.war en Payara..." -ForegroundColor Cyan
docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $activePassFile deploy --force=true --contextroot /cafeteria-app /workspace/target/cafeteria-app.war
$deployCode = $LASTEXITCODE
docker compose exec -T payara rm -f $passFile | Out-Null

if ($deployCode -ne 0) {
    Write-Error "El despliegue falló (código $deployCode). Revisa: docker compose logs --tail=60 payara"
}

Write-Host "Aplicación desplegada correctamente en: http://localhost:${httpPort}/cafeteria-app/" -ForegroundColor Green
Write-Host "API REST disponible en:                http://localhost:${httpPort}/cafeteria-app/api/productos" -ForegroundColor Green

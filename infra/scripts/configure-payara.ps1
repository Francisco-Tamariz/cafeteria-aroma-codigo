# Script PowerShell para configurar el Pool JDBC y DataSource en Payara 6
$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

$envFile = ".env"
if (-not (Test-Path $envFile)) {
    Copy-Item ".env.example" $envFile
    Write-Host "Se creó infra/.env desde .env.example." -ForegroundColor Yellow
}

$envVars = @{}
Get-Content $envFile | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
        $envVars[$matches[1].Trim()] = $matches[2].Trim()
    }
}

$dbName = $envVars["MYSQL_DATABASE"]
$dbUser = $envVars["MYSQL_USER"]
$dbPass = $envVars["MYSQL_PASSWORD"]
$adminUser = if ($envVars["PAYARA_ADMIN_USER"]) { $envVars["PAYARA_ADMIN_USER"] } else { "admin" }
$adminPass = if ($envVars["PAYARA_ADMIN_PASSWORD"]) { $envVars["PAYARA_ADMIN_PASSWORD"] } else { "admin" }

$asadmin = "/opt/payara/appserver/bin/asadmin"
$passFile = "/tmp/cafeteria-asadmin-pass"

function Write-PassFile($password) {
    docker compose exec -T payara sh -c "umask 077; printf 'AS_ADMIN_PASSWORD=%s\n' '$password' > $passFile"
}

Write-Host "Esperando a que Payara esté listo y validando credenciales..." -ForegroundColor Cyan
$prevPref = $ErrorActionPreference
$ErrorActionPreference = "Continue"

$ready = $false
$activePassFile = $passFile

for ($i = 1; $i -le 24; $i++) {
    # 1) Probar archivo oficial generado por la imagen Payara (/opt/payara/passwordFile)
    docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile /opt/payara/passwordFile list-jdbc-connection-pools 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        $activePassFile = "/opt/payara/passwordFile"
        $ready = $true
        break
    }

    # 2) Probar contraseña configurada en .env (sin CRLF)
    Write-PassFile $adminPass
    docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $passFile list-jdbc-connection-pools 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        $activePassFile = $passFile
        $ready = $true
        break
    }

    # 3) Probar contraseña por defecto de Payara ('admin')
    Write-PassFile "admin"
    docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $passFile list-jdbc-connection-pools 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        $activePassFile = $passFile
        $ready = $true
        break
    }

    Start-Sleep -Seconds 5
}
$ErrorActionPreference = $prevPref

if (-not $ready) {
    Write-Error "No fue posible autenticarse en Payara. Revisa: docker compose logs --tail=50 payara"
}

$pools = docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $activePassFile list-jdbc-connection-pools
if ($pools -notmatch "CafeteriaPool") {
    $props = "serverName=mysql:port=3306:databaseName=${dbName}:user=${dbUser}:password=${dbPass}:useSSL=false:allowPublicKeyRetrieval=true:connectionTimeZone=SERVER"
    docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $activePassFile create-jdbc-connection-pool `
        --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource `
        --restype javax.sql.DataSource `
        --steadypoolsize 2 `
        --maxpoolsize 20 `
        "--property=$props" `
        CafeteriaPool
    if ($LASTEXITCODE -ne 0) { Write-Error "Falló la creación de CafeteriaPool." }
}

docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $activePassFile ping-connection-pool CafeteriaPool
if ($LASTEXITCODE -ne 0) { Write-Error "Falló el ping al pool JDBC CafeteriaPool." }

$resources = docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $activePassFile list-jdbc-resources
if ($resources -notmatch "jdbc/CafeteriaDS") {
    docker compose exec -T payara $asadmin --host localhost --port 4848 --user $adminUser --passwordfile $activePassFile create-jdbc-resource `
        --connectionpoolid CafeteriaPool --target server jdbc/CafeteriaDS
    if ($LASTEXITCODE -ne 0) { Write-Error "Falló la creación de jdbc/CafeteriaDS." }
}

docker compose exec -T payara rm -f $passFile | Out-Null
Write-Host "DataSource jdbc/CafeteriaDS configurado y verificado correctamente." -ForegroundColor Green

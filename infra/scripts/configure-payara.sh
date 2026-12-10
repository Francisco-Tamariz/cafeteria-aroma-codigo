#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

if [[ ! -f .env ]]; then
  cp .env.example .env
fi

set -a
source .env
set +a

ASADMIN=/opt/payara/appserver/bin/asadmin
PASSFILE=/tmp/cafeteria-asadmin-pass

printf 'AS_ADMIN_PASSWORD=%s\n' "$PAYARA_ADMIN_PASSWORD" |
  docker compose exec -T payara sh -c 'umask 077; cat > /tmp/cafeteria-asadmin-pass'

cleanup() {
  docker compose exec -T payara rm -f "$PASSFILE" >/dev/null 2>&1 || true
}
trap cleanup EXIT

asadmin() {
  docker compose exec -T payara "$ASADMIN" \
    --host localhost --port 4848 \
    --user "$PAYARA_ADMIN_USER" \
    --passwordfile "$PASSFILE" "$@"
}

if ! asadmin list-jdbc-connection-pools | grep -qE '(^|[[:space:]])CafeteriaPool([[:space:]]|$)'; then
  asadmin create-jdbc-connection-pool \
    --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource \
    --restype javax.sql.DataSource \
    --steadypoolsize 2 --maxpoolsize 20 \
    "--property=serverName=mysql:port=3306:databaseName=${MYSQL_DATABASE}:user=${MYSQL_USER}:password=${MYSQL_PASSWORD}:useSSL=false:allowPublicKeyRetrieval=true:connectionTimeZone=SERVER" \
    CafeteriaPool
fi

asadmin ping-connection-pool CafeteriaPool

if ! asadmin list-jdbc-resources | grep -q 'jdbc/CafeteriaDS'; then
  asadmin create-jdbc-resource --connectionpoolid CafeteriaPool --target server jdbc/CafeteriaDS
fi

echo "DataSource jdbc/CafeteriaDS configurado correctamente."

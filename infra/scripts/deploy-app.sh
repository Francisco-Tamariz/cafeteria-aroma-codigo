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

if [[ ! -f ../target/cafeteria-app.war ]]; then
  echo "No existe ../target/cafeteria-app.war. Ejecuta primero: mvn clean verify"
  exit 1
fi

ASADMIN=/opt/payara/appserver/bin/asadmin
PASSFILE=/tmp/cafeteria-asadmin-pass

printf 'AS_ADMIN_PASSWORD=%s\n' "$PAYARA_ADMIN_PASSWORD" |
  docker compose exec -T payara sh -c 'umask 077; cat > /tmp/cafeteria-asadmin-pass'

cleanup() {
  docker compose exec -T payara rm -f "$PASSFILE" >/dev/null 2>&1 || true
}
trap cleanup EXIT

docker compose exec -T payara "$ASADMIN" \
  --host localhost --port 4848 \
  --user "$PAYARA_ADMIN_USER" \
  --passwordfile "$PASSFILE" \
  deploy --force=true --contextroot /cafeteria-app /workspace/target/cafeteria-app.war

echo "Aplicación desplegada en http://localhost:${PAYARA_HTTP_PORT:-8085}/cafeteria-app/"

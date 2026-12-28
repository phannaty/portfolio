#!/bin/bash
# Builds and tests on this computer, then deploys to the server over SSH.
# Usage: SERVER=user@your-server ./deploy.sh
set -euo pipefail

: "${SERVER:?Usage: SERVER=user@your-server ./deploy.sh}"
APP_DIR="${APP_DIR:-/opt/stack/apps/portfolio}"
WWW_DIR="${WWW_DIR:-/opt/stack/apps/www/phannaty/dist}"
cd "$(dirname "$0")"

echo "==> Building and testing the backend..."
(cd portfolio-api && ./mvnw -q clean package)

echo "==> Building the frontend..."
(cd portfolio-frontend && npm ci --no-audit --no-fund && npm run build)

echo "==> Uploading..."
scp -q portfolio-api/target/portfolio-api-*.jar "$SERVER:$APP_DIR/app.jar.new"
# index.html goes last, so it never points to files that aren't there yet
rsync -a --exclude index.html portfolio-frontend/dist/ "$SERVER:$WWW_DIR/"
rsync -a portfolio-frontend/dist/index.html "$SERVER:$WWW_DIR/index.html"

echo "==> Restarting the API..."
ssh "$SERVER" "bash -s -- '$APP_DIR'" <<'REMOTE'
set -euo pipefail
cd "$1"

start_api() {
  docker compose up -d --force-recreate api
  for _ in $(seq 1 45); do
    [ "$(docker inspect portfolio-api --format '{{.State.Health.Status}}')" = healthy ] && return 0
    sleep 2
  done
  return 1
}

[ -f app.jar ] && cp -p app.jar app.jar.previous
chmod 644 app.jar.new
mv app.jar.new app.jar

if ! start_api; then
  echo "The new version did not become healthy."
  docker logs --tail 40 portfolio-api
  if [ -f app.jar.previous ]; then
    echo "Restoring the previous version..."
    cp -p app.jar.previous app.jar
    start_api
  fi
  exit 1
fi
REMOTE

echo "==> Done."

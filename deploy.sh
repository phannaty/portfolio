#!/bin/bash
set -e

# Set these in your server environment or .env file on the server
# CF_ZONE_ID and CF_API_TOKEN from Cloudflare dashboard → API Tokens
CF_ZONE_ID="${CF_ZONE_ID:-}"
CF_API_TOKEN="${CF_API_TOKEN:-}"

echo "==> Pulling latest from GitLab..."
cd /var/www/phannaty-java-spring-boot
git fetch origin
git reset --hard origin/master

echo "==> Building frontend..."
cd portfolio-frontend
npm install
npx vite build

echo "==> Building backend..."
cd ../portfolio-api
./mvnw clean package -DskipTests
cp target/*.jar /opt/portfolio/portfolio-api.jar

echo "==> Restarting Spring Boot..."
systemctl restart portfolio-api

echo "==> Reloading nginx..."
systemctl reload nginx

if [ -n "$CF_ZONE_ID" ] && [ -n "$CF_API_TOKEN" ]; then
  echo "==> Purging Cloudflare cache..."
  curl -s -X POST "https://api.cloudflare.com/client/v4/zones/${CF_ZONE_ID}/purge_cache" \
    -H "Authorization: Bearer ${CF_API_TOKEN}" \
    -H "Content-Type: application/json" \
    -d '{"purge_everything":true}' | grep -o '"success":[a-z]*'
fi

echo "==> Done. Site is live."

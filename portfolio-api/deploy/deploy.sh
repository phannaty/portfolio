#!/bin/bash
# ─── Deploy script ─────────────────────────────────────────────────────────────
# Usage: ./deploy/deploy.sh user@your-server-ip
# Laravel equivalent: your existing deployment script / Deployer / Forge
#
# What it does:
#   1. Build the JAR locally
#   2. Upload the JAR to the server (scp — like rsync for a single file)
#   3. Restart the systemd service

set -e   # Exit immediately on error

SERVER=$1

if [ -z "$SERVER" ]; then
    echo "Usage: ./deploy/deploy.sh user@your-server-ip"
    exit 1
fi

echo "Building JAR..."
./mvnw clean package -DskipTests -q

echo "Uploading to $SERVER..."
scp target/portfolio-api-*.jar "$SERVER:/var/www/portfolio-api/portfolio-api.jar"

echo "Restarting service on $SERVER..."
ssh "$SERVER" "sudo systemctl restart portfolio-api && sudo systemctl status portfolio-api --no-pager"

echo "Deploy complete. Checking health..."
# Give the service 5 seconds to start, then check health
sleep 5
curl -sf "https://api.phannaty.com/actuator/health" && echo "API is healthy."
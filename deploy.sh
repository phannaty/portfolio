#!/bin/bash
set -e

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

echo "==> Done. Site is live."

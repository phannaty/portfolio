# Portfolio — Full Setup Guide
**From scratch to production**

Stack: Java 17 · Spring Boot 3.5 · Vue 3 · Vite · Tailwind CSS v4 · MySQL · Nginx · Ubuntu

---

## Architecture Overview

```
Browser
  │
  ▼
Cloudflare (DNS + SSL proxy)
  │
  ▼
Nginx (Ubuntu VPS)
  ├── /        → Vue 3 static files  (portfolio-frontend/dist/)
  └── /api/    → Spring Boot         (localhost:8088)
                      │
                      ▼
                   MySQL (portfolio_db)
```

---

## Part 1 — Creating a Project from Scratch

This is the equivalent of `composer create-project laravel/laravel example-app`.

### 1.1 Create the Spring Boot backend

**Option A — Website (easiest)**

Go to **https://start.spring.io** and configure:

| Setting | Value |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.5.x |
| Group | com.yourname |
| Artifact | portfolio-api |
| Packaging | Jar |
| Java | 17 |

Add these dependencies:
- Spring Web
- Spring Data JPA
- Spring Security
- MySQL Driver
- Flyway Migration
- Lombok

Click **Generate** → downloads a ZIP → unzip → open in IDE.

**Option B — Spring CLI**

```bash
# Install Spring CLI
brew install spring-boot

# Create project
spring init \
  --dependencies=web,data-jpa,security,mysql,flyway,lombok \
  --java-version=17 \
  --build=maven \
  --group-id=com.phannaty \
  --artifact-id=portfolio-api \
  portfolio-api
```

### 1.2 Create the Vue frontend

```bash
# Equivalent to: composer create-project laravel/laravel frontend
npm create vue@latest portfolio-frontend

# Select when prompted:
# ✔ Add TypeScript?         → Yes
# ✔ Add Vue Router?         → Yes
# ✔ Add Pinia?              → No
# ✔ Add Vitest?             → No
# ✔ Add ESLint?             → No

cd portfolio-frontend
npm install
npm run dev
# App runs at http://localhost:5173
```

### 1.3 Laravel vs Spring Boot comparison

| Laravel | Spring Boot + Vue |
|---|---|
| `composer create-project laravel/laravel app` | `start.spring.io` → download ZIP |
| `npm create vue@latest` | `npm create vue@latest portfolio-frontend` |
| `php artisan serve` → `:8000` | `./mvnw spring-boot:run` → `:8088` |
| `.env` file | `application.properties` |
| `routes/api.php` | `@RestController` classes |
| `app/Models/` | `model/` (JPA entities with `@Entity`) |
| Eloquent ORM | Spring Data JPA + Hibernate |
| `php artisan make:migration` | Create `V2__name.sql` in `db/migration/` |
| `php artisan migrate` | Automatic on Spring Boot startup (Flyway) |
| `php artisan db:seed` | Automatic on Spring Boot startup (DataSeeder) |
| `composer install` | `./mvnw` downloads deps on first run |
| `composer.json` | `pom.xml` |
| `vendor/` | `~/.m2/repository/` (Maven local cache) |

---

## Part 2 — Prerequisites

### Local machine

| Tool | Version | Install |
|---|---|---|
| Java JDK | 17 | https://adoptium.net |
| Maven | 3.9+ | Bundled via `./mvnw` wrapper — no install needed |
| Node.js | 20+ | https://nodejs.org |
| Git | any | https://git-scm.com |

Verify installs:
```bash
java -version       # openjdk 17...
node -v             # v20...
npm -v              # 10...
git --version
```

---

## Part 3 — Clone & Run Locally

### 2.1 Clone the repo
```bash
git clone https://github.com/phannaty/portfolio.git
cd portfolio
```

### 2.2 Run the backend (Spring Boot)

The backend uses **H2 in-memory database** by default — no MySQL needed locally.

```bash
cd portfolio-api
./mvnw spring-boot:run
```

First run downloads dependencies (~2 min). When you see:
```
Started PortfolioApiApplication in X seconds
```

API is live at `http://localhost:8088`

Test it:
```bash
curl http://localhost:8088/api/v1/profile
curl http://localhost:8088/api/v1/experiences
curl http://localhost:8088/api/v1/projects
```

> **H2 console** (dev only): http://localhost:8088/h2-console
> JDBC URL: `jdbc:h2:mem:portfoliodb` · User: `sa` · Password: *(empty)*

### 2.3 Run the frontend (Vue 3)

Open a new terminal:

```bash
cd portfolio-frontend
npm install
npm run dev
```

App is live at `http://localhost:5173`

The Vite dev server proxies `/api/` requests to `localhost:8088` automatically — no CORS setup needed locally.

### 2.4 Project structure

```
portfolio/
├── portfolio-api/                  # Spring Boot backend
│   ├── src/main/java/com/phannaty/portfolio/
│   │   ├── config/
│   │   │   ├── DataSeeder.java     # Seeds DB on startup
│   │   │   ├── SecurityConfig.java
│   │   │   └── CorsConfig.java
│   │   ├── controller/             # REST endpoints
│   │   ├── service/                # Business logic
│   │   ├── model/                  # JPA entities
│   │   └── repository/             # Spring Data repos
│   └── src/main/resources/
│       ├── application.properties          # Dev config (H2)
│       ├── application-prod.properties     # Prod config (MySQL)
│       └── db/migration/                   # Flyway SQL migrations
│           ├── V1__create_schema.sql
│           └── V2__add_project_store_urls.sql
│
├── portfolio-frontend/             # Vue 3 frontend
│   ├── src/
│   │   ├── api/
│   │   │   ├── client.js           # Axios instance (base URL + JWT interceptor)
│   │   │   └── portfolio.js        # API calls (getProfile, getProjects, etc.)
│   │   ├── views/                  # Page components
│   │   │   ├── HomeView.vue
│   │   │   ├── ExperienceView.vue
│   │   │   ├── ProjectsView.vue
│   │   │   ├── SkillsView.vue
│   │   │   ├── ContactView.vue
│   │   │   ├── LoginView.vue       # /login (admin)
│   │   │   └── AdminView.vue       # /admin (JWT protected)
│   │   ├── router/index.ts         # Vue Router + auth guard
│   │   └── App.vue                 # Nav shell
│   └── public/
│       ├── profile.jpeg            # Profile photo
│       ├── logo-icon.png           # Original logo
│       └── logo-icon-light.png     # Light variant (used in nav + favicon)
│
├── deploy.sh                       # One-command production deploy
└── DEPLOYMENT.md                   # This file
```

### 2.5 Admin login (local)

The `DataSeeder` seeds an admin user on every startup (H2 resets on restart):
- URL: `http://localhost:5173/login`
- Username: `admin`
- Password: printed in the backend startup log (random on each start), or set your own with `ADMIN_PASSWORD=... ./mvnw spring-boot:run`

---

## Part 4 — Making Changes

### Backend changes
Edit Java files → Spring Boot auto-reloads (devtools) or restart manually:
```bash
# Ctrl+C to stop, then:
./mvnw spring-boot:run
```

Data is **reset on every restart** in dev (H2 in-memory). `DataSeeder.java` re-seeds fresh each time — edit it to update your portfolio content.

### Frontend changes
Vue hot-reloads instantly — just save the file, browser updates automatically.

### Adding a new migration
Create `portfolio-api/src/main/resources/db/migration/V3__your_change.sql`:
```sql
ALTER TABLE projects ADD COLUMN github_url VARCHAR(512);
```

Flyway runs it automatically on next Spring Boot startup.

### Push changes
```bash
git add .
git commit -m "describe your change"
git push origin main
```

---

## Part 5 — Production Server Setup (One-time)

### 4.1 Create a VPS

DigitalOcean → Create Droplet:
- **Image:** Ubuntu 22.04 LTS
- **Size:** $6/month (1 vCPU · 1GB RAM)
- **Auth:** SSH key

SSH in:
```bash
ssh root@YOUR_SERVER_IP
```

### 4.2 Install server dependencies
```bash
apt update && apt upgrade -y

# Java 17
apt install -y openjdk-17-jdk

# Maven
apt install -y maven

# Node.js 20
curl -fsSL https://deb.nodesource.com/setup_20.x | bash -
apt install -y nodejs

# MySQL
apt install -y mysql-server
mysql_secure_installation

# Nginx + SSL
apt install -y nginx certbot python3-certbot-nginx
```

### 4.3 Set up MySQL
```bash
mysql -u root -p
```
```sql
CREATE DATABASE portfolio_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'portfolio'@'localhost' IDENTIFIED BY 'YOUR_STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON portfolio_db.* TO 'portfolio'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 4.4 Clone the repo on the server
```bash
cd /var/www
git clone https://github.com/phannaty/portfolio.git phannaty-java-spring-boot
```

### 4.5 Create required directories
```bash
mkdir -p /opt/portfolio
mkdir -p /var/log/portfolio-api
```

---

## Part 6 — Configure systemd Service (One-time)

Create `/etc/portfolio-api.env` for the secrets. Never commit this file:
```bash
install -m 600 /dev/null /etc/portfolio-api.env
nano /etc/portfolio-api.env
```
```ini
DB_USERNAME=portfolio
DB_PASSWORD=YOUR_STRONG_PASSWORD
JWT_SECRET=OUTPUT_OF_openssl_rand_-hex_32
ADMIN_PASSWORD=OUTPUT_OF_openssl_rand_-hex_16
```

To change the admin password later, edit `ADMIN_PASSWORD` and restart the service.

Create `/etc/systemd/system/portfolio-api.service`:
```ini
[Unit]
Description=Portfolio Spring Boot API
After=network.target mysql.service

[Service]
WorkingDirectory=/opt/portfolio
ExecStart=/usr/bin/java -jar /opt/portfolio/portfolio-api.jar --spring.profiles.active=prod
EnvironmentFile=/etc/portfolio-api.env
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

Enable (but don't start yet):
```bash
systemctl daemon-reload
systemctl enable portfolio-api
```

---

## Part 7 — Configure Nginx (One-time)

Create `/etc/nginx/sites-available/portfolio`:
```nginx
server {
    listen 80;
    server_name phanna.info www.phanna.info;

    root /var/www/phannaty-java-spring-boot/portfolio-frontend/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8088/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Enable and test:
```bash
ln -s /etc/nginx/sites-available/portfolio /etc/nginx/sites-enabled/
nginx -t
systemctl reload nginx
```

---

## Part 8 — SSL Certificate (One-time)

Point your domain **A record** → `YOUR_SERVER_IP` and wait ~10 min, then:

```bash
certbot --nginx -d phanna.info -d www.phanna.info
```

Auto-renews every 90 days — no action needed.

---

## Part 9 — First Deployment

Run the deploy script (builds everything and starts the service):
```bash
chmod +x /var/www/phannaty-java-spring-boot/deploy.sh
/var/www/phannaty-java-spring-boot/deploy.sh
```

Then start Spring Boot for the first time:
```bash
systemctl start portfolio-api
systemctl status portfolio-api   # should show "active (running)"
```

Verify the site is live:
```bash
curl http://localhost:8088/api/v1/profile   # API direct
curl https://phanna.info/api/v1/profile    # API through Nginx
```

Visit `https://phanna.info` in your browser.

---

## Part 10 — Every Future Deployment

**Local machine — push changes:**
```bash
git add .
git commit -m "your update"
git push origin main
```

**Server — deploy:**
```bash
/var/www/phannaty-java-spring-boot/deploy.sh
```

---

## Part 11 — deploy.sh (reference)

```bash
#!/bin/bash
set -e

echo "==> Pulling latest from GitHub..."
cd /var/www/phannaty-java-spring-boot
git fetch origin
git reset --hard origin/main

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

echo "==> Done. Site is live."
```

---

## Part 12 — Health Checks

```bash
# Spring Boot status
systemctl status portfolio-api

# Live Spring Boot logs
journalctl -u portfolio-api -f

# Test API directly
curl http://localhost:8088/api/v1/profile

# Test API through Nginx
curl https://phanna.info/api/v1/profile

# Nginx error logs
tail -50 /var/log/nginx/error.log
```

---

## Part 13 — Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `403 Forbidden` | Nginx root path wrong or `dist/` missing | Check Nginx `root` directive; rebuild frontend |
| `502 Bad Gateway` | Spring Boot not running | `systemctl status portfolio-api` + `journalctl -u portfolio-api -f` |
| Spring Boot crash loop | Wrong DB credentials or JWT secret | Check the values in `/etc/portfolio-api.env` |
| `217/USER` systemd error | Invalid `User=` in service file | Remove `User=` line from the service file |
| `git pull` merge conflict | Server has uncommitted local changes | `git reset --hard origin/main` then pull |
| `npm run build` TS errors | TypeScript type-check failing on server | Use `npx vite build` instead |
| `npm ci` error | `package-lock.json` out of sync | Use `npm install` instead |
| `Permission denied` on deploy.sh | Missing execute bit | `chmod +x deploy.sh` |
| API 404 on production | Wrong Nginx proxy path | Ensure `location /api/` block proxies to `localhost:8088` |
| Data not showing | Spring Boot seeder skipped | DB already has data — add via `/admin` or reset DB |

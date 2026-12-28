# Portfolio — Full Setup Guide
**From scratch to production**

Stack: Java 17 · Spring Boot 3.5 · Vue 3 · Vite · Tailwind CSS v4 · MySQL · Docker · Caddy · Ubuntu

---

## Architecture Overview

```
Browser
  │
  ▼
Cloudflare (DNS + SSL proxy)
  │
  ▼
Caddy (Docker, Ubuntu server)
  ├── /        → Vue 3 static files  (portfolio-frontend/dist/)
  └── /api/    → Spring Boot         (portfolio-api:8088)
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
├── deploy/                         # Caddy, Docker Compose and .env examples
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

Production runs in Docker on one Ubuntu server:

| Container | Job |
|---|---|
| Caddy | HTTPS, static Vue files, and proxying `/api/` to the API |
| `portfolio-api` | Runs the Spring Boot JAR on Java 17 |
| MySQL 8 | Database |

Caddy and MySQL are shared with other apps, so they have their own Compose projects. The config files in this repo cover only the portfolio.

### 5.1 Shared networks
```bash
docker network create proxy   # Caddy ↔ apps
docker network create data    # apps ↔ MySQL
```

Caddy must be on `proxy` and MySQL on `data`. Caddy also needs these folders mounted:

| On the server | In the Caddy container |
|---|---|
| `/opt/stack/apps/www` | `/srv/www` |
| Folder with the site files | `/etc/caddy/sites` |

The main Caddyfile loads every site with `import /etc/caddy/sites/*.caddy`.

### 5.2 Create the database
```sql
CREATE DATABASE portfolio_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'portfolio'@'%' IDENTIFIED BY 'YOUR_STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON portfolio_db.* TO 'portfolio'@'%';
```

Don't publish the MySQL port. Only containers on the `data` network need it.

### 5.3 Create the app folders
```bash
mkdir -p /opt/stack/apps/portfolio /opt/stack/apps/www/phannaty/dist
```

Copy `deploy/compose.yml` and `deploy/.env.example` to `/opt/stack/apps/portfolio/`, then:
```bash
cd /opt/stack/apps/portfolio
mv .env.example .env
chmod 600 .env
nano .env      # fill in the real values
```

Never commit the real `.env`.

---

## Part 6 — Domain and HTTPS (One-time)

1. In Cloudflare, add A records for `phanna.info` and `www` pointing to the server, and set SSL/TLS mode to **Full (strict)**.
2. Copy `deploy/Caddyfile` to the Caddy sites folder as `phanna.caddy`.
3. Check the config, then reload without downtime:

```bash
docker exec CADDY_CONTAINER caddy validate --config /etc/caddy/Caddyfile
docker exec CADDY_CONTAINER caddy reload --config /etc/caddy/Caddyfile
```

Caddy gets the certificates and renews them automatically, so certbot isn't needed.

---

## Part 7 — Deploy

Run this from your own computer, for the first deployment and every later one:
```bash
SERVER=user@your-server ./deploy.sh
```

The script:
1. Builds the backend and runs all tests
2. Builds the frontend
3. Uploads both to the server
4. Restarts the API and waits until it is healthy
5. Restores the previous API version if the new one fails to start

Flyway applies new database migrations when the API starts. Restoring the previous version does not undo a migration, so back up the database first if you added one.

### Turn on email alerts

New contact messages can be emailed to you. Create a Gmail app password at https://myaccount.google.com/apppasswords, copy `deploy/set-mail-password.sh` to `/opt/stack/apps/portfolio/`, then run it there:

```bash
./set-mail-password.sh
```

### Change the admin password
Edit `ADMIN_PASSWORD` in `/opt/stack/apps/portfolio/.env`, then:
```bash
docker compose up -d --force-recreate api
```

---

## Part 8 — Health Checks

```bash
# On the server
docker ps --filter name=portfolio-api
docker logs -f portfolio-api

# From anywhere
curl https://phanna.info/api/v1/profile
```

---

## Part 9 — Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `502 Bad Gateway` | API not running, or not on the `proxy` network | `docker logs portfolio-api` |
| API keeps restarting | Wrong database details or a missing value in `.env` | Check `.env` against `deploy/.env.example` |
| `403 Invalid CORS request` | Domain not allowed by the API | Add it to `CORS_ALLOWED_ORIGINS` in `.env` and re-create the container |
| Cloudflare error `525` | Caddy has no certificate for the domain yet | Check the site file is loaded, then read the Caddy logs |
| `.env` change has no effect | A plain restart doesn't reload `.env` | `docker compose up -d --force-recreate api` |
| Content changes in `DataSeeder.java` don't show | The seeder only fills an empty database | Edit the data in `/admin` or in MySQL |

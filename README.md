# Portfolio API: my first Spring Boot project

The REST API behind my portfolio site, [phanna.info](https://phanna.info), with a Vue 3 frontend.

I have worked mainly with Laravel for 10+ years. This is my first project in Java and Spring Boot, and I built it to learn the framework on something real. Many comments in the code map a Spring concept to its Laravel equivalent. They are my learning notes, and may help other Laravel developers making the same move.

## Tech stack

| Area | Tools |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Spring Web, Spring Data JPA |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Database | H2 in memory for development, MySQL in production, Flyway migrations |
| Testing | JUnit 5, MockMvc, Spring Security Test |
| Frontend | Vue 3, Vite, Tailwind CSS |
| Deployment | Docker Compose, Caddy (automatic HTTPS), Cloudflare |

## What it does

- Serves profile, experience, project and skill data through a versioned REST API
- Protects write endpoints with stateless JWT authentication
- Limits login attempts (5 per minute) and contact messages (3 per minute) per client IP
- Saves contact messages and emails them to the site owner in the background
- Validates login and contact input, and returns errors as JSON from one global exception handler
- Manages the database schema with Flyway instead of Hibernate auto-DDL
- Keeps development and production settings in separate profiles, with production secrets read from environment variables

## API

Base path: `/api/v1`

| Method | Endpoint | Access |
|---|---|---|
| `POST` | `/auth/login` | Public, rate limited |
| `GET` | `/profile` | Public |
| `GET` | `/skills` | Public |
| `GET` | `/experiences`, `/experiences/{id}` | Public |
| `POST` `PUT` `DELETE` | `/experiences`, `/experiences/{id}` | JWT |
| `GET` | `/projects`, `/projects/{id}` | Public |
| `POST` `PUT` `DELETE` | `/projects`, `/projects/{id}` | JWT |
| `POST` | `/contact` | Public, rate limited |

## Run it locally

You need JDK 17 or later. No database setup is required, because development uses H2 in memory with sample data.

```bash
cd portfolio-api
./mvnw spring-boot:run
```

The API starts on port 8088:

```bash
curl http://localhost:8088/api/v1/projects
```

To run the frontend (Node 20.19+ or 22.12+), in a second terminal:

```bash
cd portfolio-frontend
npm install
npm run dev
```

Then open http://localhost:5173.

## Tests

```bash
cd portfolio-api
./mvnw test
```

## Code structure

```
portfolio-api/src/main/java/com/phannaty/portfolio/
├── config/       Security, CORS, exception handling, sample data
├── controller/   REST endpoints
├── dto/          Request and response objects
├── model/        JPA entities
├── repository/   Spring Data repositories
├── security/     JWT filter and rate limiters
└── service/      Business logic
```

Flyway migrations are in `portfolio-api/src/main/resources/db/migration/`. Server setup is described in [DEPLOYMENT.md](DEPLOYMENT.md).

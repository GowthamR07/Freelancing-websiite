# ExpertEase

[![Java 17](https://img.shields.io/badge/Java-17-blue)](pom.xml) [![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-green)](pom.xml)

A web app where clients find freelancers by skill and experience, send them a project request, and track the work until it is done.

![Freelancer dashboard](docs/screenshots/dashboard.png)

More screens: [search](docs/screenshots/search.png), [hire form](docs/screenshots/hire.png)

## Features

- Client and freelancer accounts with login, logout and BCrypt password hashing
- Search by skill and minimum experience, with pagination
- Hire requests that the freelancer can accept or decline
- A dashboard for each side showing only their own projects
- Status rules enforced on the server: only the freelancer can accept, only the client can complete

## Tech stack

Java 17, Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation), MySQL 8, Flyway, HTML/CSS/JavaScript, JUnit, Mockito, GitHub Actions.

## Architecture

```mermaid
flowchart LR
    Browser["HTML + JS pages"] -->|JSON, session cookie, CSRF token| Security["Spring Security"]
    Security --> Controllers --> Services --> Repositories --> MySQL[(MySQL)]
    Flyway -->|creates tables| MySQL
```

```mermaid
erDiagram
    accounts ||--o| freelancer_profiles : "has (freelancers only)"
    accounts ||--o{ projects : "requests (client)"
    freelancer_profiles ||--o{ projects : "works on"
    freelancer_profiles ||--o{ freelancer_skills : lists
    skills ||--o{ freelancer_skills : "used in"
```

Project status:

```mermaid
stateDiagram-v2
    [*] --> PENDING : client sends request
    PENDING --> IN_PROGRESS : freelancer accepts
    PENDING --> CANCELLED : either side
    IN_PROGRESS --> COMPLETED : client
    IN_PROGRESS --> CANCELLED : client
```

## Run it

You need JDK 17 or newer, Maven 3.6.3 or newer, and MySQL 8 running locally.

```powershell
# Windows PowerShell
$env:DB_PASSWORD = "your-mysql-password"
mvn spring-boot:run
```

```bash
# macOS or Linux
DB_PASSWORD='your-mysql-password' mvn spring-boot:run
```

Open http://localhost:8080. The `expertease` database and its tables are created on first start.

| Variable | Default |
|---|---|
| `DB_PASSWORD` | none, required |
| `DB_USERNAME` | `root` |
| `DB_URL` | `jdbc:mysql://localhost:3306/expertease?createDatabaseIfNotExist=true` |

## Test it

```
mvn verify
```

Tests use an in-memory H2 database, so MySQL is not needed. They cover the status rules, the services, and the full API including security.

## API

| Method | Path | Who | Purpose |
|---|---|---|---|
| POST | `/api/users/register` | anyone | Register a client |
| POST | `/api/freelancers/register` | anyone | Register a freelancer |
| POST | `/api/auth/login` | anyone | Log in (form fields `email`, `password`) |
| POST | `/api/auth/logout` | logged in | Log out |
| GET | `/api/auth/me` | anyone | Current account, or 204 |
| GET | `/api/freelancers?skill=&minExperience=&page=&size=` | anyone | Search |
| GET | `/api/freelancers/{id}` | anyone | One public profile |
| POST | `/api/projects/hire` | client | Send a project request |
| GET | `/api/projects` | logged in | My projects |
| GET | `/api/projects/{id}` | client or freelancer on it | One project |
| PUT | `/api/projects/{id}/status` | client or freelancer on it | Change status |

Every POST and PUT needs the `X-XSRF-TOKEN` header, copied from the `XSRF-TOKEN` cookie. Errors use the standard problem-details JSON, with an `errors` object for invalid fields.

## Known limits

- No email verification, password reset or login rate limiting
- No payments, messaging or reviews
- Not deployed; a deployment needs HTTPS and `server.servlet.session.cookie.secure=true`

## Background

ExpertEase began as a team project. This version adds accounts and security, a new database schema, dashboards, validation and automated tests to that original.

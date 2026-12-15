# Smart City Issue Tracker

A full-stack web app where citizens report city problems (garbage, electricity, water, roads) and municipal staff track and resolve them. Each role sees a different dashboard, and issues are grouped into a separate table per category.

## Features

- Citizen sign-up and login
- Three roles: **Citizen**, **Officer** (one department each) and **Admin**
- Citizens report issues and follow their status
- Officers see and update only their own department's issues
- Admins see every issue and manage user roles and departments
- Dashboard with status counts (Open, In progress, Resolved) and one table per category
- Passwords stored as BCrypt hashes, with role checks on every API call

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite |
| Backend | Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA |
| Database | MySQL 8 |
| Testing | JUnit 5, MockMvc, H2 (backend), Vitest (frontend) |

## Project structure

```
project/
  backend/
    pom.xml
    src/main/java/com/smartcity/
      App.java              application entry point
      Role, Category, Status    enums
      User, Issue           database entities
      UserRepo, IssueRepo   database access
      SecurityConfig        login and access rules
      ApiController         REST endpoints
      DataSeeder            demo users (remove before real use)
    src/main/resources/application.properties
    src/test/java/com/smartcity/IssueApiTest.java
  frontend/
    vite.config.js          proxies /api to the backend
    src/
      api.js                request helper and login header
      App.jsx               login, dashboard, tables, user admin
      styles.css
```

## Getting started

### Requirements

- JDK 17 or newer
- Maven (or Eclipse with Maven support)
- Node.js 18 or newer
- MySQL 8

### 1. Database

In MySQL Workbench, run:

```sql
CREATE DATABASE IF NOT EXISTS smartcity;
CREATE USER IF NOT EXISTS 'smartcity'@'localhost' IDENTIFIED BY 'choose-a-password';
GRANT ALL PRIVILEGES ON smartcity.* TO 'smartcity'@'localhost';
```

Tables are created automatically when the backend starts.

### 2. Backend

Edit `backend/src/main/resources/application.properties` so the port and user match your MySQL setup. Prefer an environment variable for the password:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smartcity?allowPublicKeyRetrieval=true&useSSL=false
spring.datasource.username=smartcity
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

Set `DB_PASSWORD` in your environment (in Eclipse: Run Configurations, then Environment), then start the app:

```
cd backend
mvn spring-boot:run
```

It runs on http://localhost:8080. Look for `Started App` in the console.

### 3. Frontend

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Keep the backend running at the same time.

## Demo accounts

Created automatically by `DataSeeder` on first start. For local practice only.

| Username | Password | Role | Sees |
|---|---|---|---|
| admin | admin123 | Admin | All issues, user management |
| electric | officer123 | Officer | Electricity issues |
| garbage | officer123 | Officer | Garbage issues |
| citizen | citizen123 | Citizen | Own issues, report form |

## API

| Method | Path | Access |
|---|---|---|
| POST | /api/register | Anyone |
| GET | /api/me | Logged in |
| GET | /api/issues | Logged in (results depend on role) |
| POST | /api/issues | Logged in |
| PATCH | /api/issues/{id} | Admin, or the officer of that category |
| GET | /api/admin/users | Admin |
| PATCH | /api/admin/users/{id} | Admin |

## Database design

- `users` (id, username, password hash, role, department)
- `issues` (id, title, description, location, category, status, created_at, reporter_id)

All issues share one table with a `category` column. The dashboard draws one table per category, so adding a new category needs one new enum value and no new table.

## Tests

```
cd backend && mvn test        # API and permission tests
cd frontend && npm test       # frontend unit test
```

## Roadmap

- [ ] JWT authentication instead of Basic auth
- [ ] Search, filters and pagination
- [ ] Photo upload for issues
- [ ] Map view with GPS pins
- [ ] Comments, status history and email notifications
- [ ] Deployment

## Before deploying

- Delete `DataSeeder.java` and create real accounts
- Replace Basic auth with JWT
- Keep all secrets in environment variables
- Serve everything over HTTPS

## Screenshots

Add screenshots of the login page, the citizen view and the admin dashboard here.

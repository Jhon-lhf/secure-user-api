# Secure User API

A production-ready REST API for user management built with **Spring Boot 3**, featuring JWT authentication, role-based
access control, and full OpenAPI documentation.

---

## Tech Stack

| Layer            | Technology                          |
|------------------|-------------------------------------|
| Framework        | Spring Boot 3.5                     |
| Security         | Spring Security 6 + JWT (JJWT 0.12) |
| Persistence      | Spring Data JPA + PostgreSQL        |
| Validation       | Jakarta Bean Validation             |
| Documentation    | SpringDoc OpenAPI 3 (Swagger UI)    |
| Testing          | JUnit 5 + Mockito + MockMvc         |
| Containerization | Docker + Docker Compose             |

---

## Quick Start (Docker)

The fastest way to run the project — no local Java or PostgreSQL required.

```bash
git clone https://github.com/Jhon-lhf/secure-user-api.git
cd secure-user-api
docker-compose up --build
```

The API will be available at `http://localhost:8080`.  
Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

> **Stop:** `Ctrl+C`  
> **Stop and remove containers:** `docker-compose down`  
> **Stop and remove containers + database data:** `docker-compose down -v`

---

## Local Development (IntelliJ / Maven)

**Requirements:** Java 17+, Maven 3.9+, PostgreSQL 15+

1. Create the database:

```sql
CREATE
DATABASE secure_api_db;
CREATE
USER dev_user WITH PASSWORD 'devpass123';
GRANT ALL PRIVILEGES ON DATABASE
secure_api_db TO dev_user;
```

2. Set environment variables in IntelliJ (`Run → Edit Configurations → Environment Variables`):

```
DB_URL=jdbc:postgresql://localhost:5432/secure_api_db
DB_USERNAME=dev_user
DB_PASSWORD=devpass123
JWT_SECRET=4A614E645267556B58703273357638792F423F4528482B4D6251655468576D5A
```

3. Run:

```bash
./mvnw spring-boot:run
```

---

## API Endpoints

### Authentication — no token required

| Method | Endpoint                  | Description                                    |
|--------|---------------------------|------------------------------------------------|
| `POST` | `/api/demo/auth/register` | Create a new account                           |
| `POST` | `/api/demo/auth/login`    | Login — returns access + refresh token         |
| `POST` | `/api/demo/auth/refresh`  | Get a new access token using the refresh token |
| `POST` | `/api/demo/auth/logout`   | Revoke the refresh token                       |

### Users — JWT required

| Method | Endpoint                  | Role              | Description                 |
|--------|---------------------------|-------------------|-----------------------------|
| `GET`  | `/api/demo/users`         | `ADMIN`           | Paginated list of all users |
| `GET`  | `/api/demo/users/{id}`    | `ADMIN` or own ID | Get user by ID              |
| `GET`  | `/api/demo/users/profile` | Any               | Get own profile             |

---

## Authentication Flow

```
1. POST /auth/register      → create account
2. POST /auth/login         → get { token, refreshToken }
3. GET  /api/demo/users/profile
   Authorization: Bearer <token>
                            → access protected resource

// When the access token expires (15 min):
4. POST /auth/refresh       → { refreshToken } → new { token, refreshToken }

// On logout:
5. POST /auth/logout        → { refreshToken } → refresh token revoked
```

---

## Token Lifecycle

| Token              | Validity   | Storage recommendation            |
|--------------------|------------|-----------------------------------|
| Access token (JWT) | 15 minutes | Memory (never localStorage)       |
| Refresh token      | 7 days     | HttpOnly cookie or secure storage |

---

## Error Format

All errors follow [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457):

```json
{
  "type": "https://api.demo.example.com/errors/validation-failed",
  "title": "Validation Error",
  "status": 400,
  "detail": "One or more fields of the request are invalid",
  "errors": {
    "password": "Password must be at least 8 characters"
  },
  "timestamp": "2026-04-01T10:00:00"
}
```

---

## Running Tests

```bash
./mvnw test
```

The test suite includes:

- **Controller tests** (`@SpringBootTest` + `MockMvc`): auth flows, validation, HTTP status codes, security rules
- **Service unit tests** (Mockito): business logic, edge cases, no-user-enumeration guarantee

---

## Project Structure

```
src/
├── main/java/com/jhonatan/secureuserapi/
│   ├── config/          # Spring Security, OpenAPI configuration
│   ├── controller/      # REST controllers (AuthController, UserController)
│   ├── dto/             # Request/Response DTOs with validation and OpenAPI annotations
│   ├── exception/       # Custom exceptions + GlobalExceptionHandler (RFC 9457)
│   ├── mapper/          # Entity → DTO mappers
│   ├── model/           # JPA entities (User, RefreshToken)
│   ├── repository/      # Spring Data JPA repositories
│   ├── security/        # JWT filter, JwtService, CustomUserDetails
│   └── service/         # Business logic interfaces and implementations
└── test/
    └── ...              # Controller and service tests
```

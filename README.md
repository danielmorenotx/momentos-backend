# Momentos Backend

A Spring Boot REST API for storing memories with sensory details (sight, sound, smell, taste, touch).

## Tech Stack

- Java 21
- Spring Boot 4.x
- Spring Security with JWT Authentication
- PostgreSQL
- Docker

## Getting Started

### Prerequisites

- Java 21
- Docker Desktop
- Gradle (or use the included wrapper)

### 1. Start PostgreSQL

```bash
docker-compose up -d
```

### 2. Run the Application

```bash
./gradlew bootRun
```

The API will be available at `http://localhost:8080`

## Environment Variables

The application uses sensible defaults for local development. In production, set these environment variables:

| Variable | Description | Default |
|----------|-------------|---------|
| `DATABASE_URL` | PostgreSQL connection URL | `jdbc:postgresql://localhost:5432/momentos` |
| `DATABASE_USERNAME` | Database username | `momentos` |
| `DATABASE_PASSWORD` | Database password | `momentos123` |
| `JWT_SECRET` | Secret key for signing JWTs (min 256 bits) | Dev default (change in production!) |
| `JWT_EXPIRATION` | Token expiration in milliseconds | `86400000` (24 hours) |

## API Endpoints

### Authentication (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Create a new account |
| POST | `/api/auth/login` | Login and get JWT token |

### Memories (Protected - requires JWT)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/memories` | Get all memories |
| GET | `/api/memories/{id}` | Get a specific memory |
| POST | `/api/memories` | Create a new memory |
| PUT | `/api/memories/{id}` | Update a memory |
| DELETE | `/api/memories/{id}` | Delete a memory |

### People (Protected - requires JWT)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/people` | Get all people |
| GET | `/api/people/autocomplete?query=` | Autocomplete search |

## Using the API

### 1. Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "password123", "name": "John"}'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "password123"}'
```

### 3. Access Protected Endpoints

```bash
curl http://localhost:8080/api/memories \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Project Structure

```
src/main/java/com/moments/momentos_backend/
├── config/          # Security configuration
├── controller/      # REST controllers
├── dto/             # Data Transfer Objects
├── model/           # JPA entities
├── repository/      # Database repositories
├── security/        # JWT filter
└── service/         # Business logic
```

## Documentation

- [Spring Security Guide](docs/SPRING_SECURITY_GUIDE.md) - Detailed explanation of JWT authentication

# Employee API

A CRUD REST API for managing employees, built with Spring Boot 3, Spring Data JPA, H2, and OpenAPI/Swagger.

## Prerequisites

- Java 21

## Build & Run

```bash
./mvnw spring-boot:run
```

Or on Windows:

```cmd
mvnw.cmd spring-boot:run
```

The application starts on `http://localhost:8080`.

## API Documentation

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:employeedb`, user: `sa`, no password)

## API Endpoints

| Method | URL                    | Description         |
|--------|------------------------|---------------------|
| POST   | /api/employees         | Create employee     |
| GET    | /api/employees         | Get all employees   |
| GET    | /api/employees/{id}    | Get employee by ID  |
| PUT    | /api/employees/{id}    | Update employee     |
| DELETE | /api/employees/{id}    | Delete employee     |

## Example curl Requests

**Create Employee:**
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Alice","lastName":"Williams","email":"alice@example.com","department":"HR","salary":65000}'
```

**Get All Employees:**
```bash
curl http://localhost:8080/api/employees
```

**Get Employee by ID:**
```bash
curl http://localhost:8080/api/employees/1
```

**Update Employee:**
```bash
curl -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john.doe@example.com","department":"Management","salary":90000}'
```

**Delete Employee:**
```bash
curl -X DELETE http://localhost:8080/api/employees/1
```

## Project Structure

```
src/main/java/com/example/employeeapi/
├── config/          # OpenAPI config, data initializer
├── controller/      # REST controllers
├── dto/             # Request/Response DTOs
├── entity/          # JPA entities
├── exception/       # Global exception handling
├── repository/      # Spring Data JPA repositories
└── service/         # Business logic
```

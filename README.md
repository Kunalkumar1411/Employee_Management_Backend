# Employee Management API

A Java 17 and Spring Boot REST API for employee records, backed by MySQL.

## Run

Start MySQL and ensure the credentials in `src/main/resources/application.properties` are correct. The configured URL creates the `employee_management` database if it does not already exist. Start the application with:

```powershell
mvn spring-boot:run
```

Run the integration tests with `mvn test`; tests use an isolated in-memory H2 database.

## API Documentation

Swagger UI: `http://localhost:8080/swagger-ui/index.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/employees` | Create an employee |
| `GET` | `/api/employees` | List employees; optionally filter with `?status=ACTIVE` |
| `GET` | `/api/employees/{id}` | Fetch an employee |
| `PUT` | `/api/employees/{id}` | Replace employee details |
| `DELETE` | `/api/employees/{id}` | Delete an employee |
| `GET` | `/api/employees/search?name=Jane` | Search by name and/or `department` |
| `GET` | `/api/employees/department/{department}` | Filter by department |
| `GET` | `/api/employees/status/{status}` | Filter by status (`ACTIVE` or `INACTIVE`) |

Create and update requests require `name`, `email`, `mobileNumber`, `department`, `designation`, `salary`, `joiningDate` (`yyyy-MM-dd`), and `status`. Email is case-insensitively unique, salary must be positive, and mobile numbers must contain 10–15 digits in international format (optionally prefixed by `+`). Spaces, parentheses, periods, and hyphens are accepted and removed when stored.
# Employee Management REST API

A simple REST API for creating and managing employee records. It is built with Java 17, Spring Boot, Spring Data JPA, and MySQL.

## What this project does

- Creates, reads, updates, and deletes employees.
- Searches employees by name or department.
- Validates employee details and returns clear error responses.
- Provides interactive API documentation through Swagger UI.
- Includes integration tests that use an in-memory H2 database.

## Requirements

Install these before starting:

1. **Java 17** — check with `java -version`.
2. **Maven 3.6.3 or later** — check with `mvn -version`.
3. **MySQL Server** — make sure the server is running and you have a MySQL username and password.
4. **Git** — required to clone the project.

## Run the application

Follow these steps in PowerShell from the project folder.

### 1. Clone the repository

```powershell
git clone https://github.com/Kunalkumar1411/Employee_Management_Backend.git
cd Employee_Management_Backend
```

### 2. Configure MySQL

In the project root (the same folder as `pom.xml`), create a file named `.env`. Add these settings and replace the username and password with your MySQL credentials:

```properties
DB_URL=jdbc:mysql://localhost:3306/employee_management?createDatabaseIfNotExist=true
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
```

If your MySQL server uses a different host or port, update `DB_URL`. The database name is `employee_management`; MySQL can create it automatically when the configured account has permission. The application creates or updates the required table when it starts.

If you are upgrading an existing database from a version that had employee status, remove that old column once before restarting the application. Hibernate's `update` setting does not remove columns that are no longer in the entity:

```sql
ALTER TABLE employees DROP COLUMN status;
```

This permanently removes the old status values. Back up the database first if you need to keep them.

> Keep your `.env` file private. It is excluded from Git; do not commit real database credentials.

### 3. Run the tests (optional)

```powershell
mvn clean test
```

The tests use the in-memory H2 database, so MySQL does not need to be configured to run them. A successful test run ends with `BUILD SUCCESS`.

### 4. Start the application

Make sure MySQL is running and your `.env` values are correct, then run:

```powershell
mvn spring-boot:run
```

When startup succeeds, the application is available at `http://localhost:8080`. Keep this terminal open while using the API. Press `Ctrl+C` to stop the application.

## Open Swagger UI

With the application running, open <http://localhost:8080/swagger-ui/index.html> in your browser. Expand an endpoint, choose **Try it out**, enter the required values, and choose **Execute**.

## Available API endpoints

All endpoints use the base URL `http://localhost:8080`.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/employees` | Create an employee |
| `GET` | `/api/employees` | Get all employees |
| `GET` | `/api/employees/{id}` | Get one employee by ID |
| `PUT` | `/api/employees/{id}` | Update an employee |
| `DELETE` | `/api/employees/{id}` | Delete an employee |
| `GET` | `/api/employees/search?name=Jane` | Search by name |
| `GET` | `/api/employees/search?department=Engineering` | Search by department |
| `GET` | `/api/employees/search?name=Jane&department=Engineering` | Search by name **or** department |
| `GET` | `/api/employees/department/{department}` | Get employees in a department |

The search endpoint needs at least one of `name` or `department`. If both are supplied, an employee is returned when either value matches. List and search endpoints return a JSON array; when there are no matches, the response is `[]`.

## Create your first employee

With the application running, open a **second** PowerShell window and send this request:

```powershell
$body = @{
    name = 'Jane Doe'
    email = 'jane.doe@example.com'
    mobileNumber = '9876543210'
    department = 'Engineering'
    designation = 'Developer'
    salary = 75000.00
    joiningDate = '2020-01-15'
} | ConvertTo-Json

Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' `
    -Method Post `
    -ContentType 'application/json' `
    -Body $body
```

The response has status `201 Created` and includes the new employee. The database generates the `id`, so your ID may be different. Enter the mobile number as exactly 10 digits, with no spaces or punctuation. To list employees, open <http://localhost:8080/api/employees> or use the matching `GET` endpoint in Swagger UI.

## Validation and errors

Every create and update request must include `name`, `email`, `mobileNumber`, `department`, `designation`, `salary`, and `joiningDate`.

- Email must be valid and unique (email matching is case-insensitive).
- Salary must be greater than zero.
- Joining date must use `yyyy-MM-dd` format and cannot be in the future.
- Mobile number must contain exactly 10 digits, using digits only (no spaces or punctuation).

| Status | Meaning |
| --- | --- |
| `200 OK` | Request succeeded, for example a read or update |
| `201 Created` | Employee was created |
| `204 No Content` | Employee was deleted |
| `400 Bad Request` | Request data is invalid |
| `404 Not Found` | Employee ID was not found |
| `409 Conflict` | Email address is already in use |

Error responses include a message and, for validation errors, field-specific details.

## Project structure

```text
Employee_Management_Backend/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/employeemanagement/
    │   │   ├── EmployeeManagementApplication.java
    │   │   ├── config/
    │   │   │   └── OpenApiConfiguration.java
    │   │   ├── controller/
    │   │   │   └── EmployeeController.java
    │   │   ├── dto/
    │   │   │   ├── EmployeeRequest.java
    │   │   │   └── EmployeeResponse.java
    │   │   ├── entity/
    │   │   │   └── Employee.java
    │   │   ├── exception/
    │   │   │   ├── ApiError.java
    │   │   │   ├── DuplicateEmailException.java
    │   │   │   ├── EmployeeNotFoundException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/
    │   │   │   └── EmployeeRepository.java
    │   │   └── service/
    │   │       └── EmployeeService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/com/example/employeemanagement/
        │   └── EmployeeApiIntegrationTest.java
        └── resources/
            └── application.properties
```

- `controller` receives HTTP requests and returns API responses.
- `dto` contains the employee request and response models.
- `entity` contains the employee database model.
- `repository` performs database operations.
- `service` contains employee business logic.
- `exception` contains custom errors and centralized error handling.
- `config` contains Swagger/OpenAPI configuration.
- `src/test` contains API integration tests and their H2 configuration.
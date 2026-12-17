# Employee Management REST API

A REST API for managing employee records, built with Java 17 and Spring Boot. This guide explains how to clone, configure, run, and test the application.

## Features

- Create, retrieve, update, and delete employee records
- Search by employee name and/or department; filter by status
- Request validation and centralized error responses
- Case-insensitive email uniqueness
- Swagger UI and OpenAPI documentation
- Integration tests using an in-memory H2 database; MySQL is not required to run the tests

## Technology Stack

- Java 17
- Spring Boot 3.3.5, Spring Web, Spring Data JPA, and Hibernate
- MySQL with MySQL Connector/J
- Maven
- Jakarta Bean Validation
- Springdoc OpenAPI / Swagger UI
- JUnit, Spring Boot Test, and H2 for testing

## Prerequisites

Install or configure the following before running the application:

1. Java Development Kit (JDK) 17. Verify the installed version:
   ```powershell
   java -version
   ```
   The output should show version `17`.
2. Maven 3.6.3 or later. Verify the installation:
   ```powershell
   mvn -version
   ```
3. A running MySQL Server and a MySQL account with permission to create the application database.
4. Git, if you are cloning the repository from GitHub.

## Clone the Repository

Run these commands in PowerShell or a terminal:

```powershell
git clone https://github.com/Kunalkumar1411/Employee_Management_Backend.git
cd Employee_Management_Backend
```

## Configure MySQL

Database connection settings are in `src/main/resources/application.properties`. The current local configuration is:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employee_management?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

Before starting the application, set `spring.datasource.username` and `spring.datasource.password` to credentials that work on your MySQL installation. If MySQL uses a different port, update `3306` in the connection URL. The MySQL server must be running. The `createDatabaseIfNotExist=true` option creates `employee_management` on connection if it does not exist and the configured MySQL account has permission to create it. Hibernate updates the table schema based on the entities because `spring.jpa.hibernate.ddl-auto=update` is configured.

> **Security:** The repository currently contains the local example values `root` / `root`. Replace them with your own local credentials before running the application. Do not commit real or production database passwords to a public repository. If a real password has already been pushed, rotate it; changing the file does not remove the password from Git history.

## Build, Test, and Run

Run these commands from the project root, where `pom.xml` is located.

1. Compile the project and run the integration tests:
   ```powershell
   mvn clean test
   ```
   A successful run ends with `BUILD SUCCESS`. Tests use the in-memory H2 database configured in `src/test/resources/application.properties`, so MySQL credentials are not needed for this step.
2. Start the application:
   ```powershell
   mvn spring-boot:run
   ```
3. When startup succeeds, the console reports that `EmployeeManagementApplication` has started and the server is listening on port `8080`. Keep this terminal open; the API is available at `http://localhost:8080`.
4. To stop the application, press `Ctrl+C` in the terminal.

To build and run the packaged JAR instead:

```powershell
mvn clean package
java -jar target/employee-management-0.0.1-SNAPSHOT.jar
```

## Swagger UI

With the application running, open either URL in a browser:

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

In Swagger UI, expand an endpoint and select **Try it out** to send a request.

## API Endpoints

Base URL: `http://localhost:8080`

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/employees` | Create an employee |
| `GET` | `/api/employees` | Retrieve all employees |
| `GET` | `/api/employees?status=ACTIVE` | Retrieve employees with the specified status |
| `GET` | `/api/employees/{id}` | Retrieve an employee by ID |
| `PUT` | `/api/employees/{id}` | Update an employee |
| `DELETE` | `/api/employees/{id}` | Delete an employee |
| `GET` | `/api/employees/search?name=Jane` | Search by name |
| `GET` | `/api/employees/search?department=Engineering` | Search by department |
| `GET` | `/api/employees/search?name=Jane&department=Engineering` | Search by name or department; matching either value returns an employee |
| `GET` | `/api/employees/department/{department}` | Retrieve employees by department |
| `GET` | `/api/employees/status/{status}` | Retrieve employees by status |

Valid status values are `ACTIVE` and `INACTIVE`. The search endpoint requires at least one of the `name` or `department` query parameters.

## Create an Employee

With the application running, open a second PowerShell window and submit this request:

```powershell
$body = @{
    name = 'Jane Doe'
    email = 'jane.doe@example.com'
    mobileNumber = '+91 (98765) 43210'
    department = 'Engineering'
    designation = 'Developer'
    salary = 75000.00
    joiningDate = '2020-01-15'
    status = 'ACTIVE'
} | ConvertTo-Json

Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' `
    -Method Post `
    -ContentType 'application/json' `
    -Body $body
```

The API responds with HTTP `201 Created`, a `Location` header for the new employee, and a JSON response. The database generates the employee `id`, so its value will differ. Formatting characters are removed from the mobile number before it is stored and returned. The response will look like this:

```json
{
  "id": 1,
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "mobileNumber": "+919876543210",
  "department": "Engineering",
  "designation": "Developer",
  "salary": 75000.00,
  "joiningDate": "2020-01-15",
  "status": "ACTIVE"
}
```

To view all employees, open <http://localhost:8080/api/employees> in a browser. If no employees have been created, the response is an empty JSON array: `[]`.

## Validation and Error Responses

Create and update requests require all of these fields: `name`, `email`, `mobileNumber`, `department`, `designation`, `salary`, `joiningDate`, and `status`.

- The email address must be valid and unique, ignoring letter case.
- The salary must be greater than zero.
- `joiningDate` must use the `yyyy-MM-dd` format and cannot be in the future.
- The mobile number must contain 10–15 digits. A leading `+`, spaces, parentheses, periods, and hyphens are accepted; formatting characters are removed when the number is stored.
- `status` must be `ACTIVE` or `INACTIVE`.

Common HTTP responses:

| Status | Meaning |
| --- | --- |
| `200 OK` | The request succeeded, such as a successful read or update |
| `201 Created` | The employee was created |
| `204 No Content` | The employee was deleted |
| `400 Bad Request` | The request is malformed or contains invalid values |
| `404 Not Found` | No employee exists with the requested ID |
| `409 Conflict` | The email is already in use or the request conflicts with an existing record |

Error responses contain `timestamp`, `status`, `error`, `message`, `path`, and `fieldErrors`. For validation errors, `fieldErrors` maps each invalid field to its error message.

## Project Structure

```text
src/main/java/com/example/employeemanagement/
├── controller/   # REST API endpoints
├── dto/          # Request and response models
├── entity/       # JPA entity and employee status
├── exception/    # Custom exceptions and global error handling
├── repository/   # Spring Data JPA database operations
└── service/      # Business logic
src/main/resources/application.properties  # MySQL and application settings
src/test/                                    # Integration tests and H2 configuration
pom.xml                                      # Maven dependencies and build settings
```
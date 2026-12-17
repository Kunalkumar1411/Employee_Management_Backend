# Employee Management REST API

A REST API for managing employee records, built with Java 17 and Spring Boot. This guide explains how to clone, configure, run, and test the application.

## Features

- Create, retrieve, update, and delete employee records
- Search by employee name and/or department; filter by status
- Pagination and sorting for employee collection endpoints
- JWT bearer authentication with `USER` and `ADMIN` roles
- Request validation and centralized error responses
- Case-insensitive email uniqueness
- Swagger UI and OpenAPI documentation
- Integration tests using an in-memory H2 database; MySQL is not required to run the tests

## Technology Stack

- Java 17
- Spring Boot 3.3.5, Spring Web, Spring Data JPA, and Hibernate
- Spring Security and JJWT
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

## Configure Authentication

The API requires a Base64-encoded JWT signing key that decodes to at least 32 bytes. It also needs the credentials for the first administrator. Set these environment variables in the same PowerShell window that you will use to start the application:

```powershell
$bytes = New-Object byte[] 32
$random = [Security.Cryptography.RandomNumberGenerator]::Create()
$random.GetBytes($bytes)
$random.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:ADMIN_USERNAME = 'admin'
$env:ADMIN_PASSWORD = 'replace-with-a-unique-password-of-at-least-12-characters'
```

Keep the generated `JWT_SECRET` stable across restarts; changing it invalidates all previously issued tokens. Keep the signing key and administrator password private, and do not commit them to the repository. The administrator is created on first startup only when both `ADMIN_USERNAME` and `ADMIN_PASSWORD` are set. Public registration always creates a `USER`; it cannot assign administrator privileges. If the configured username already belongs to a non-admin account, startup fails instead of silently elevating it.

The same environment variables must be set again in a new terminal session. The JWT lifetime defaults to one hour and can be changed with `JWT_EXPIRATION_MS` (milliseconds).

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
   Before this step, complete the [authentication configuration](#configure-authentication). Without a valid `JWT_SECRET`, the application will not start.
3. When startup succeeds, the console reports that `EmployeeManagementApplication` has started and the server is listening on port `8080`. Keep this terminal open; the API is available at `http://localhost:8080`.
4. To stop the application, press `Ctrl+C` in the terminal.

To build and run the packaged JAR instead:

```powershell
mvn clean package
java -jar target/employee-management-0.0.1-SNAPSHOT.jar
```

## Swagger UI

With the application running, open this URL in a browser:

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>

The **Authentication** section contains `POST /api/auth/register` and `POST /api/auth/login`. Expand an endpoint, select **Try it out**, enter the JSON request body, and select **Execute**. Registration creates a regular `USER` account; to sign in as an administrator, use the bootstrap credentials configured with `ADMIN_USERNAME` and `ADMIN_PASSWORD`.

## Authentication and Authorization

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register a regular `USER` account |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT |

Both authentication endpoints are public and do not require a token. Their successful responses include `accessToken`, `tokenType`, `expiresIn` (seconds), `username`, and `role`. In Swagger UI, select **Authorize**, paste the `accessToken` value (without adding `Bearer `), and authorize to try protected employee endpoints. Both roles can read employee records; only `ADMIN` can create, update, or delete employees. The error responses document validation failures, duplicate usernames, and invalid credentials.

Example registration request (new accounts receive only the `USER` role):

```json
{
  "username": "jane.reader",
  "password": "a-unique-password"
}
```

Example login request:

```json
{
  "username": "admin",
  "password": "the-password-configured-in-ADMIN_PASSWORD"
}
```

The response contains `accessToken`, `tokenType`, `expiresIn`, `username`, and `role`. The database stores a BCrypt hash, never the submitted password.

## API Endpoints

Base URL: `http://localhost:8080`

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/employees` | Create an employee |
| `GET` | `/api/employees?page=0&size=20&sort=id,asc` | Retrieve a page of employees; optionally filter with `status` |
| `GET` | `/api/employees?status=ACTIVE&page=0&size=20` | Retrieve a page with the specified status |
| `GET` | `/api/employees/{id}` | Retrieve an employee by ID |
| `PUT` | `/api/employees/{id}` | Update an employee |
| `DELETE` | `/api/employees/{id}` | Delete an employee |
| `GET` | `/api/employees/search?name=Jane&page=0&size=20` | Search by name |
| `GET` | `/api/employees/search?department=Engineering&page=0&size=20` | Search by department |
| `GET` | `/api/employees/search?name=Jane&department=Engineering` | Search by name or department; matching either value returns an employee |
| `GET` | `/api/employees/department/{department}?page=0&size=20` | Retrieve a page by department |
| `GET` | `/api/employees/status/{status}?page=0&size=20` | Retrieve a page by status |

Valid status values are `ACTIVE` and `INACTIVE`. The search endpoint requires at least one of the `name` or `department` query parameters. Collection endpoints default to page `0`, size `20`, sorted by `id` ascending; `size` must be between `1` and `100`. The `sort` parameter accepts one employee field and an optional direction (`asc` or `desc`); sortable fields are `id`, `name`, `email`, `mobileNumber`, `department`, `designation`, `salary`, `joiningDate`, and `status`.

A paginated response contains a `content` array and page metadata:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

## Create an Employee

With the application running, open a second PowerShell window, set the administrator password you configured earlier, and log in to obtain a token:

```powershell
$loginBody = @{
    username = 'admin'
    password = 'replace-with-your-configured-admin-password'
} | ConvertTo-Json

$auth = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' `
    -Method Post `
    -ContentType 'application/json' `
    -Body $loginBody
$headers = @{ Authorization = "Bearer $($auth.accessToken)" }
```

Use the token in the employee creation request:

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
    -Headers $headers `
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

To view the first page of employees, send an authenticated GET request to `/api/employees?page=0&size=20`. If no employees have been created, `content` is an empty array.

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
| `401 Unauthorized` | A valid bearer token is required |
| `403 Forbidden` | The authenticated account does not have the required role |
| `404 Not Found` | No employee exists with the requested ID |
| `409 Conflict` | The email is already in use or the request conflicts with an existing record |

Error responses contain `timestamp`, `status`, `error`, `message`, `path`, and `fieldErrors`. For validation errors, `fieldErrors` maps each invalid field to its error message.

## Project Structure

```text
src/main/java/com/example/employeemanagement/
├── controller/   # REST API endpoints
├── config/        # OpenAPI configuration
├── dto/           # Request and response models
├── entity/        # JPA entities, status, and account roles
├── exception/    # Custom exceptions and global error handling
├── repository/    # Spring Data JPA database operations
├── security/      # JWT filters, security policy, and admin bootstrap
└── service/       # Business logic and authentication
src/main/resources/application.properties  # MySQL and application settings
src/test/                                    # Integration tests and H2 configuration
pom.xml                                      # Maven dependencies and build settings
```
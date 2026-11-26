# 🧑‍💼 Employee API

A simple Spring Boot REST API for managing employees.
This project demonstrates CRUD operations, JPA integration with MySQL, and testing setup with JUnit and MockMvc.

---

## 🚀 Features

- Create, Read, Update, and Delete (CRUD) employees
- JWT Bearer authentication on all `/api/employees` endpoints
- RESTful endpoints using Spring Boot
- JPA and Hibernate for ORM
- MySQL database integration
- Validation using jakarta.validation
- Unit and integration tests using JUnit 5 & MockMvc

---

## 🧱 Project Structure

employee-api/
├── src/
│   ├── main/
│   │   ├── java/com/example/employee_api/
│   │   │   ├── controller/EmployeeController.java
│   │   │   ├── security/                 (JWT filter + security config)
│   │   │   ├── model/Employee.java
│   │   │   ├── repository/EmployeeRepository.java
│   │   └── resources/
│   │       ├── application.properties
│   └── test/
│       └── java/com/example/employee_api/
│           └── EmployeeControllerTest.java
├── pom.xml
└── README.md

---

## ⚙️ Requirements

- Java 21
- Maven 3.9+
- MySQL 8+
- (Optional) IntelliJ IDEA or VS Code

---

## 🔧 Configuration

Create a file `src/main/resources/application.properties` and add:

spring.datasource.url=jdbc:mysql://localhost:3306/employee_db
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

Authentication additionally needs the shared HS256 secret (at least 32 bytes).
It is read from the `JWT_SECRET` environment variable and must have the same
value as `JWT_SECRET` in the auth backend (`user-auth-node-mysql`) and the
Lumen authors backend:

```bash
export JWT_SECRET=<the same long random secret used by the other backends>
```

`application.properties` has a development-only placeholder default; always
set `JWT_SECRET` in real deployments.

---

## 🔐 Authentication

This API does not issue tokens. Log in at the auth backend
(`POST http://localhost:3000/login` with `email` and `password`) to get a JWT,
then send it on every `/api/employees` request:

```
Authorization: Bearer <jwt>
```

The signature and expiry are verified locally with the shared secret — there
is no runtime call to the auth backend and no local user table. Requests with
a missing, invalid or expired token get `401 Unauthorized` with
`{"error":"Unauthorized"}`. `/` and `/health` remain public.

---

## ▶️ Running the Application

1️⃣ Build the project:
mvn clean install

2️⃣ Run with Maven:
mvn spring-boot:run

Or using the generated JAR:
java -jar target/employee-api-0.0.1-SNAPSHOT.jar

---

## 🐳 Docker

The Compose stack builds the API and starts a MySQL 8 container for it.

All runtime settings (including the database password) live in a gitignored `.env` file — there are no secrets hardcoded in `docker-compose.yml`. Compose loads `.env` automatically, so a plain `docker compose up -d` works with no `--env-file` flag; this also suits Git-driven rebuilds that only run `docker compose up -d`. Keep `.env` in the project directory on the server: git updates leave it alone, but a fresh clone will not contain it, so create it from `.env.example` on a new machine.

```bash
cp .env.example .env   # then edit .env, especially MYSQL_ROOT_PASSWORD
docker compose up -d --build   # older installs: docker-compose up -d --build
```

- API: http://localhost:8086/api/employees (host port controlled by `APP_PORT`)
- MySQL: runs only on the internal Compose network as `db:3306` and is **not published on the host**, so it cannot clash with another MySQL container. DB `employee_db`, user `root`. For a DB shell use `docker exec -it employee-api-db mysql -uroot -p`.

Stop with `docker compose down`. Add `-v` to also delete the database volume.

### Configuration (`.env`)

| Variable | Example value | Purpose |
|----------|---------------|---------|
| `APP_PORT` | `8086` | Host port mapped to the API (container port is always `8080`) |
| `SERVER_PORT` | `8080` | Port the app listens on inside the container |
| `MYSQL_DATABASE` | `employee_db` | Database created in the MySQL container |
| `MYSQL_ROOT_PASSWORD` | `change-me` | MySQL root password; the app reuses this same value for `SPRING_DATASOURCE_PASSWORD` |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://db:3306/employee_db?...` | JDBC URL used by the API |
| `SPRING_DATASOURCE_USERNAME` | `root` | DB user used by the API |
| `JWT_SECRET` | `replace-with-a-long-random-secret-value` | Shared HS256 secret; must match the auth and authors backends |

If you change `MYSQL_DATABASE`, update the database name in `SPRING_DATASOURCE_URL` as well.
To use an external MySQL instead of the bundled one, point `SPRING_DATASOURCE_URL` at that server and run `docker compose up -d --no-deps app`.

### Debian 13 (Trixie) server

1. Install Docker Engine and the Compose plugin (`docker compose version` should work).
2. Copy this project to the server, create `.env` from `.env.example`, and set a strong `MYSQL_ROOT_PASSWORD`.
3. Start it: `docker compose up -d --build`.
4. Open TCP port `8086` in your firewall / reverse proxy and browse to `http://<server-ip>:8086/api/employees`. No MySQL port needs to be opened or forwarded.

The Docker images are self-contained, so the host only needs Docker — no JDK or Maven installation.

---

## 🧪 Running Tests

mvn test

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|-----------|-------------|
| GET    | `/` or `/health` | Public status check: returns `{"status":"UP","message":"Employee API is running well","api":"/api/employees"}` |
| GET    | /api/employees | Get all employees (Bearer token required) |
| GET    | /api/employees/{id} | Get an employee by ID (Bearer token required) |
| POST   | /api/employees | Create a new employee (Bearer token required) |
| PUT    | /api/employees/{id} | Update an employee (Bearer token required) |
| DELETE | /api/employees/{id} | Delete an employee (Bearer token required) |

Opening `http://localhost:8086/` (or the server IP) now returns the JSON status message above instead of the Whitelabel 404 page. If you want to see employees, call `/api/employees`.

### Checking that the API is up

```bash
curl -i http://localhost:8086/
# on the server: curl -i http://<server-ip>:8086/
```

Expected response:

```json
{"status":"UP","message":"Employee API is running well","api":"/api/employees"}
```

### Sending a POST request with curl

POST needs three things:

1. **Header** `-H "Authorization: Bearer <jwt>"` — the token from the auth backend.
2. **Header** `-H "Content-Type: application/json"` — tells Spring the body is JSON.
3. **Payload** `-d '{ ... }'` — JSON with `name`, `department`, and `salary`.

`name` and `department` must not be blank, and `salary` must be a positive number.

```bash
curl -i -X POST http://localhost:8086/api/employees \
  -H "Authorization: Bearer <jwt>" \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","department":"Engineering","salary":75000}'
```

On the deployed server, replace `localhost` with the server IP or domain:

```bash
curl -i -X POST http://<server-ip>:8086/api/employees \
  -H "Authorization: Bearer <jwt>" \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","department":"Engineering","salary":75000}'
```

A successful call returns **HTTP 201 Created** and the saved employee, including its generated `id`:

```json
{"id":1,"name":"John Doe","department":"Engineering","salary":75000.0}
```

Then verify it was stored:

```bash
curl -H "Authorization: Bearer <jwt>" http://localhost:8086/api/employees
```

---

## 🧰 Technologies Used

- Spring Boot 3.3.5
- Spring Data JPA
- Spring Security + JJWT (HS256)
- MySQL
- Lombok
- JUnit 5
- MockMvc

---

## 🧑‍💻 Author

Abdullah
https://github.com/abdoun

---

## 🪪 License

This project is licensed under the MIT License — feel free to use and modify.

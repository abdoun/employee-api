# 🧑‍💼 Employee API

A simple Spring Boot REST API for managing employees.
This project demonstrates CRUD operations, JPA integration with MySQL, and testing setup with JUnit and MockMvc.

---

## 🚀 Features

- Create, Read, Update, and Delete (CRUD) employees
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

---

## ▶️ Running the Application

1️⃣ Build the project:
mvn clean install

2️⃣ Run with Maven:
mvn spring-boot:run

Or using the generated JAR:
java -jar target/employee-api-0.0.1-SNAPSHOT.jar

---

## 🧪 Running Tests

mvn test

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|-----------|-------------|
| GET    | /api/employees | Get all employees |
| GET    | /api/employees/{id} | Get an employee by ID |
| POST   | /api/employees | Create a new employee |
| PUT    | /api/employees/{id} | Update an employee |
| DELETE | /api/employees/{id} | Delete an employee |

Example Request (POST):

{
"name": "John Doe",
"department": "Engineering",
"salary": 75000
}

---

## 🧰 Technologies Used

- Spring Boot 3.3.5
- Spring Data JPA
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

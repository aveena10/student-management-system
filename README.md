# Student Management System

A backend REST API for managing student records, built with Java and Spring Boot as a learning project, step by step.

## Features (Phase 1)

- Add a student
- View all students
- View a student by ID
- Update student details
- Delete a student
- Search students by first or last name
- Input validation with clear error messages
- Global exception handling (404, 400, 409 responses)

## Tech Stack

- Java 21
- Spring Boot, Spring Web, Spring Data JPA, Hibernate
- PostgreSQL 17
- Maven
- Bean Validation

## Architecture

Layered design:

`Controller -> Service -> Repository -> PostgreSQL`

Packages: `entity`, `repository`, `service`, `controller`, `exception`

## API Endpoints

Base URL: `http://localhost:8081/api/students`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/` | Create a student |
| GET | `/` | Get all students |
| GET | `/{id}` | Get a student by ID |
| PUT | `/{id}` | Update a student |
| DELETE | `/{id}` | Delete a student |
| GET | `/search?keyword=` | Search by first or last name |

### Example request body

```json
{
  "firstName": "Aveena",
  "lastName": "Chopre",
  "email": "aveena@example.com",
  "phone": "9876543210",
  "dateOfBirth": "2004-05-15",
  "gender": "Female",
  "department": "CSE",
  "enrollmentYear": 2023
}
```

## How to Run

1. Install Java 21 and PostgreSQL 17.
2. Create a database named `student_management_db`.
3. In `student-management-system/src/main/resources/`, create `application-secret.properties` containing:
   ```
   spring.datasource.password=YOUR_PASSWORD
   ```
4. Run `StudentManagementSystemApplication` from IntelliJ, or use `./mvnw spring-boot:run` inside the `student-management-system` folder.
5. The API runs on `http://localhost:8081`.

## Roadmap

- Teachers and subjects
- Marks, exams and attendance
- Login with Spring Security and JWT
- HTML/CSS/JS frontend
- Timetable, announcements, payments and charts
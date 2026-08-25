# Student Management System

A **full-stack** student management platform: a secure, fully-documented **REST API** built with **Spring Boot 3**, **Java 21**, **Spring Security + JWT**, and **MySQL**, paired with a modern **React 18 + Vite** single-page frontend featuring role-based dashboards for Admin, Faculty, and Students.

---

## 📋 Table of Contents
- [Project Overview](#project-overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Package Structure](#package-structure)
- [Database Setup](#database-setup)
- [Running the Application](#running-the-application)
- [Running the Frontend](#running-the-frontend)
- [Swagger UI Usage](#swagger-ui-usage)
- [API Summary](#api-summary)
- [Environment Variables](#environment-variables)
- [Running Tests](#running-tests)

---

## 🎯 Project Overview

The Student Management System is a comprehensive full-stack solution for managing the full lifecycle of a college or university, including:
- **Authentication** (JWT-based, role-controlled)
- **Student** profile management
- **Faculty** management
- **Course** catalog and enrollment
- **Attendance** tracking
- **Marks / GPA** calculation
- **Dashboard** metrics for Admin, Faculty, and Student roles
- **CSV / Excel** data exports
- **File upload** for student photos

---

## ✅ Features

| Feature | Description |
|---|---|
| JWT Authentication | Stateless token-based auth with BCrypt password hashing |
| Role-Based Authorization | ADMIN, FACULTY, STUDENT roles enforced at both URL and method level (`@PreAuthorize`) |
| React SPA Frontend | Role-aware dashboards, tables with search/filter/pagination, modals, toasts |
| Student CRUD | Full lifecycle management with pagination, sorting, and global search |
| Faculty CRUD | Full lifecycle management with department assignment |
| Course Management | Course catalog with student enrollment and faculty assignment |
| Attendance | Mark and retrieve attendance with percentage and monthly reports |
| Marks & GPA | Upload marks with automatic grade and GPA calculation |
| Dashboard APIs | Metrics tailored for each role |
| CSV / Excel Export | Download student data in CSV or XLSX format (one click from the UI) |
| Photo Upload | Upload student profile photos from the UI |
| Auto Seeding | `data.sql` runs on startup with idempotent inserts + correct BCrypt demo accounts |
| Swagger UI | Interactive API docs with JWT testing support |
| Audit Logging | Created/Updated timestamps on all entities |
| Request Logging | Response-time logging for every request |
| Global Exception Handling | Consistent JSON error structure across all errors |
| Bean Validation | @Valid, @NotBlank, @Email, @Pattern, @Min, @Max on all inputs |
| JUnit 5 + Mockito | Unit + Integration tests with H2 in-memory DB |

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.3.1 |
| Security | Spring Security 6 + JWT (jjwt 0.12.5) |
| Persistence | Spring Data JPA + Hibernate + MySQL 8 |
| Build | Apache Maven |
| Documentation | Springdoc OpenAPI 3 (Swagger UI) |
| Validation | Jakarta Bean Validation |
| Boilerplate | Lombok 1.18.38 |
| Excel Export | Apache POI 5.2.5 |
| CSV Export | OpenCSV 5.9 |
| Testing | JUnit 5 + Mockito + H2 |
| Frontend | React 18 + Vite 5 + React Router 6 + Axios |

### Frontend Structure (`frontend/`)

```
frontend/src
├── api/client.js          # Axios instance with JWT interceptor + 401 handling
├── context/               # AuthContext (session), ToastContext (notifications)
├── components/            # Layout (sidebar/topbar), ProtectedRoute, Modal, ui widgets
└── pages/
    ├── Login.jsx / Register.jsx
    ├── admin/             # Dashboard, Students, Faculty, Courses, Attendance, Marks
    ├── faculty/           # Faculty dashboard
    └── student/           # Student dashboard, courses, results
```

---

## 📁 Package Structure

```
com.studentmanagement
├── StudentManagementApplication.java
├── config/           # OpenAPI + Response-time logging filter
├── controller/       # REST controllers (Auth, Student, Faculty, Course, Attendance, Marks, Dashboard)
├── dto/
│   ├── request/      # LoginRequest, RegisterRequest, StudentRequest, ...
│   └── response/     # ApiResponse<T>, JwtResponse, StudentResponse, ...
├── entity/           # JPA entities (User, Student, Faculty, Course, Attendance, Marks, Department)
├── exception/        # Custom exceptions + GlobalExceptionHandler
├── jwt/              # JwtUtils
├── mapper/           # Entity → DTO mappers
├── repository/       # Spring Data JPA repositories with custom JPQL
├── security/         # SecurityConfig, AuthTokenFilter, UserDetailsImpl
├── service/          # Service interfaces
│   └── impl/         # Service implementations
└── util/             # FileUploadUtil, CsvExportUtil, ExcelExportUtil
```

---

## 🗄 Database Setup

### Prerequisites
- MySQL 8.x running on `localhost:3306`
- A database user with CREATE privileges

### Steps

1. **Create the database** (the app can create it automatically via `createDatabaseIfNotExist=true` in the JDBC URL):
```sql
CREATE DATABASE IF NOT EXISTS student_management_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. The application auto-creates tables via `spring.jpa.hibernate.ddl-auto=update`, then seeds demo data from `data.sql` on every startup (`INSERT IGNORE` keeps it idempotent).

### Sample Credentials (from data.sql)
| Role    | Email                             | Password    |
|---------|-----------------------------------|-------------|
| ADMIN   | admin@studentmanagement.com       | admin123    |
| FACULTY | faculty@studentmanagement.com     | faculty123  |
| STUDENT | student@studentmanagement.com     | student123  |

---

## 🚀 Running the Application

### Prerequisites
- Java 21+
- Maven 3.8+
- MySQL 8 running locally
- Node.js 18+ (for the frontend)

### Backend

```bash
# 1. Configure database credentials in src/main/resources/application.properties
#    (defaults: root/root @ localhost:3306)

# 2. Build and run
mvn spring-boot:run

# API starts at: http://localhost:8080
```

---

## 💻 Running the Frontend

```bash
cd frontend
npm install
npm run dev
```

The dev server starts at **http://localhost:5173** and proxies `/api` + `/uploads` requests to `http://localhost:8080` automatically.

Sign in with any of the demo credentials above — the UI adapts per role:
- **ADMIN** → institution dashboard, full students/faculty/courses/attendance/marks management, CSV & Excel export
- **FACULTY** → assigned courses, mark attendance per course roster, upload marks, view results
- **STUDENT** → attendance ring, enrolled courses with per-course attendance bars, result sheet with GPA

To create a production build: `npm run build` (output in `frontend/dist`).

---

## 📖 Swagger UI Usage

1. Start the application
2. Open: **http://localhost:8080/swagger-ui/index.html**
3. **Register** a user via `POST /api/auth/register`
4. **Login** via `POST /api/auth/login` — copy the `token` from the response
5. Click the **🔒 Authorize** button at the top of Swagger UI
6. Paste `<your_token>` in the `bearerAuth` field and click **Authorize**
7. All secured endpoints are now testable from the UI

---

## 📡 API Summary

### Authentication
| Method | Endpoint             | Description                        | Auth |
|--------|----------------------|------------------------------------|------|
| POST   | /api/auth/register   | Register a new user                | ❌   |
| POST   | /api/auth/login      | Login and get JWT token            | ❌   |
| POST   | /api/auth/logout     | Logout (client discards token)     | ✅   |
| GET    | /api/auth/me         | Current user profile, role & IDs   | ✅   |

### Departments
| Method | Endpoint             | Description                          | Roles |
|--------|----------------------|--------------------------------------|-------|
| GET    | /api/departments     | List departments (used by forms)     | Public |

### Students
| Method | Endpoint                     | Description            | Roles          |
|--------|------------------------------|------------------------|----------------|
| GET    | /api/students                | Search/list students   | ALL            |
| GET    | /api/students/{id}           | Get student by ID      | ALL            |
| POST   | /api/students                | Create student         | ADMIN          |
| PUT    | /api/students/{id}           | Update student         | ADMIN          |
| DELETE | /api/students/{id}           | Delete student         | ADMIN          |
| POST   | /api/students/{id}/photo     | Upload photo           | ADMIN          |
| GET    | /api/students/export/csv     | Export CSV             | ADMIN, FACULTY |
| GET    | /api/students/export/excel   | Export Excel           | ADMIN, FACULTY |

### Faculty
| Method | Endpoint                               | Description            | Roles          |
|--------|----------------------------------------|------------------------|----------------|
| GET    | /api/faculty                           | Search faculty         | ADMIN, FACULTY |
| GET    | /api/faculty/{id}                      | Get faculty by ID      | ADMIN, FACULTY |
| POST   | /api/faculty                           | Create faculty         | ADMIN          |
| PUT    | /api/faculty/{id}                      | Update faculty         | ADMIN          |
| DELETE | /api/faculty/{id}                      | Delete faculty         | ADMIN          |
| PUT    | /api/faculty/{id}/assign-department    | Assign to department   | ADMIN          |

### Courses
| Method | Endpoint                            | Description                | Roles          |
|--------|-------------------------------------|----------------------------|----------------|
| GET    | /api/courses                        | Search courses             | ALL            |
| GET    | /api/courses/{id}                   | Get course by ID           | ALL            |
| GET    | /api/courses/{id}/students          | List enrolled students     | ADMIN, FACULTY |
| POST   | /api/courses                        | Create course              | ADMIN          |
| PUT    | /api/courses/{id}                   | Update course              | ADMIN          |
| DELETE | /api/courses/{id}                   | Delete course              | ADMIN          |
| PUT    | /api/courses/{id}/assign-faculty    | Assign faculty             | ADMIN          |
| PUT    | /api/courses/{id}/assign-students   | Enroll students (replaces) | ADMIN, FACULTY |

### Attendance
| Method | Endpoint                               | Description           | Roles          |
|--------|----------------------------------------|-----------------------|----------------|
| POST   | /api/attendance                        | Mark attendance       | ADMIN, FACULTY |
| GET    | /api/attendance/student/{id}           | View history          | ALL            |
| GET    | /api/attendance/student/{id}/percentage| Attendance %          | ALL            |
| GET    | /api/attendance/student/{id}/monthly-report | Monthly report   | ALL            |

### Marks
| Method | Endpoint                               | Description           | Roles          |
|--------|----------------------------------------|-----------------------|----------------|
| POST   | /api/marks                             | Upload marks          | ADMIN, FACULTY |
| GET    | /api/marks/student/{id}                | View all marks        | ALL            |
| GET    | /api/marks/student/{id}/gpa            | Calculate GPA         | ALL            |
| GET    | /api/marks/student/{id}/semester-result| Semester results      | ALL            |

### Dashboards
| Method | Endpoint                | Description           | Roles            |
|--------|-------------------------|-----------------------|------------------|
| GET    | /api/dashboard/admin    | Admin metrics         | ADMIN            |
| GET    | /api/dashboard/student/{id} | Student metrics   | ADMIN, STUDENT   |
| GET    | /api/dashboard/faculty/{id} | Faculty metrics   | ADMIN, FACULTY   |

> **Security note:** every write endpoint above is additionally protected with `@PreAuthorize` method-level checks, so the roles shown are enforced even if URL rules change. CORS is pre-configured for the Vite dev server (`http://localhost:5173`).

---

## ⚙️ Environment Variables

Configure these in `src/main/resources/application.properties`:

| Property | Default | Description |
|---|---|---|
| `spring.datasource.url` | jdbc:mysql://localhost:3306/student_management_db | MySQL JDBC URL |
| `spring.datasource.username` | root | DB username |
| `spring.datasource.password` | root | DB password |
| `app.jwt.secret` | (hex string) | 256-bit HMAC-SHA256 signing key |
| `app.jwt.expiration-ms` | 86400000 | Token validity in ms (24h) |
| `app.upload.dir` | uploads | Directory to store student photos |

---

## 🧪 Running Tests

```bash
# Run all unit + integration tests
mvn test

# Run only service tests
mvn test -Dtest=MarksServiceImplTest

# Run only controller tests
mvn test -Dtest=StudentControllerTest
```

Tests use the **`test` Spring profile** (`application-test.properties`) which wires an **H2 in-memory database** so no MySQL instance is required.

---

## 📐 Grading Rubric

| Total Marks | Grade | GPA |
|-------------|-------|-----|
| ≥ 90        | A     | 4.0 |
| 80 – 89     | B     | 3.0 |
| 70 – 79     | C     | 2.0 |
| 60 – 69     | D     | 1.0 |
| < 60        | F     | 0.0 |

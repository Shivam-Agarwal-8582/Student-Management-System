# Student Management System — Full Technical Documentation

---

## 1. High Level Design (HLD)

### System Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENT LAYER                             │
│          Swagger UI / Postman / Mobile App / Web App            │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTPS / REST
┌────────────────────────────▼────────────────────────────────────┐
│                   SPRING BOOT APPLICATION                        │
│                                                                  │
│  ┌────────────┐  ┌────────────┐  ┌─────────────────────────┐   │
│  │  Security  │  │  Logging   │  │   Swagger / OpenAPI 3   │   │
│  │  Filter    │  │  Filter    │  │   Documentation          │   │
│  └─────┬──────┘  └─────┬──────┘  └─────────────────────────┘   │
│        │               │                                         │
│  ┌─────▼───────────────▼──────────────────────────────────────┐ │
│  │                  CONTROLLER LAYER                           │ │
│  │  AuthController │ StudentController │ FacultyController    │ │
│  │  CourseController │ AttendanceController │ MarksController │ │
│  │  DashboardController                                       │ │
│  └────────────────────────┬────────────────────────────────────┘ │
│                           │                                      │
│  ┌────────────────────────▼────────────────────────────────────┐ │
│  │                   SERVICE LAYER                              │ │
│  │  Business Logic │ GPA Calculation │ Grade Assignment        │ │
│  │  Export Logic │ File Upload Logic │ JWT Auth Logic          │ │
│  └────────────────────────┬────────────────────────────────────┘ │
│                           │                                      │
│  ┌────────────────────────▼────────────────────────────────────┐ │
│  │                  REPOSITORY LAYER                            │ │
│  │  Spring Data JPA Repositories with Custom JPQL Queries      │ │
│  └────────────────────────┬────────────────────────────────────┘ │
└───────────────────────────┼─────────────────────────────────────┘
                            │ JDBC
┌───────────────────────────▼─────────────────────────────────────┐
│                      MySQL Database                              │
│  users │ departments │ students │ faculty │ courses              │
│  course_students │ attendance │ marks                            │
└─────────────────────────────────────────────────────────────────┘
```

### Key Design Decisions
| Decision | Choice | Reason |
|---|---|---|
| Auth Strategy | Stateless JWT | Scalable, no server-side session storage |
| Password Storage | BCrypt | Industry standard, salted hashing |
| DTO Pattern | Request/Response DTOs | Never expose internal entity models |
| Injection Type | Constructor Injection | SOLID DIP, testability, immutability |
| Mapping | Manual Mapper classes | Compile-time safety, no reflection overhead |
| Export | Apache POI + OpenCSV | Most widely used Java export libraries |
| Test DB | H2 in-memory | Fast CI/CD tests without MySQL dependency |

---

## 2. ER Diagram

```mermaid
erDiagram
    User {
        Long id PK
        String email UK
        String password
        String role
        DateTime createdDate
        DateTime updatedDate
    }

    Department {
        Long id PK
        String code UK
        String name
        DateTime createdDate
        DateTime updatedDate
    }

    Student {
        Long id PK
        Long user_id FK
        String rollNumber UK
        String name
        String email UK
        String phone
        Date dob
        String gender
        String address
        Long department_id FK
        Integer semester
        Double cgpa
        String status
        String photo
        DateTime createdDate
        DateTime updatedDate
    }

    Faculty {
        Long id PK
        Long user_id FK
        String name
        String email UK
        String phone
        String qualification
        Long department_id FK
        DateTime createdDate
        DateTime updatedDate
    }

    Course {
        Long id PK
        String courseCode UK
        String courseName
        Integer credits
        Integer semester
        Long faculty_id FK
        DateTime createdDate
        DateTime updatedDate
    }

    CourseStudents {
        Long course_id FK
        Long student_id FK
    }

    Attendance {
        Long id PK
        Long student_id FK
        Long course_id FK
        Date date
        String status
        DateTime createdDate
        DateTime updatedDate
    }

    Marks {
        Long id PK
        Long student_id FK
        Long course_id FK
        Double internalMarks
        Double externalMarks
        Double totalMarks
        String grade
        Double gpa
        DateTime createdDate
        DateTime updatedDate
    }

    User ||--o| Student : "has profile"
    User ||--o| Faculty : "has profile"
    Department ||--o{ Student : "belongs to"
    Department ||--o{ Faculty : "belongs to"
    Faculty ||--o{ Course : "teaches"
    Course ||--o{ CourseStudents : "has enrollment"
    Student ||--o{ CourseStudents : "enrolled in"
    Student ||--o{ Attendance : "has records"
    Course ||--o{ Attendance : "has records"
    Student ||--o{ Marks : "has grades"
    Course ||--o{ Marks : "has grades"
```

---

## 3. Low Level Design (LLD)

### 3.1 JWT Authentication Flow

```
Client                 Spring Security              Database
  │                         │                          │
  │  POST /api/auth/login   │                          │
  │  {email, password}      │                          │
  │────────────────────────►│                          │
  │                         │  loadUserByUsername()    │
  │                         │─────────────────────────►│
  │                         │◄─────────────────────────│
  │                         │  BCrypt.matches()        │
  │                         │  generateJwtToken()      │
  │◄────────────────────────│                          │
  │  {token, email, role}   │                          │
  │                         │                          │
  │  GET /api/students      │                          │
  │  Authorization: Bearer  │                          │
  │────────────────────────►│                          │
  │                         │  AuthTokenFilter         │
  │                         │  validateJwtToken()      │
  │                         │  SecurityContextHolder   │
  │                         │  .setAuthentication()    │
  │                         │  → proceeds to controller│
  │◄────────────────────────│                          │
  │  {success: true, data}  │                          │
```

### 3.2 Grading Algorithm

```java
double total = internalMarks + externalMarks;
if      (total >= 90) { grade = "A"; gpa = 4.0; }
else if (total >= 80) { grade = "B"; gpa = 3.0; }
else if (total >= 70) { grade = "C"; gpa = 2.0; }
else if (total >= 60) { grade = "D"; gpa = 1.0; }
else                  { grade = "F"; gpa = 0.0; }

// Auto-update student CGPA
student.setCgpa(AVG(gpa) for all marks of this student);
```

### 3.3 Security Filter Chain

```
Request → ResponseTimeLoggingFilter
        → AuthTokenFilter (parse + validate JWT)
        → UsernamePasswordAuthenticationFilter (disabled)
        → AuthorizationFilter (check roles)
        → Controller
```

### 3.4 Class Relationships

| Class | Type | Depends On |
|---|---|---|
| `AuthController` | REST Controller | `AuthService` |
| `AuthServiceImpl` | Service | `UserRepo`, `StudentRepo`, `FacultyRepo`, `DeptRepo`, `JwtUtils`, `PasswordEncoder` |
| `StudentServiceImpl` | Service | `StudentRepo`, `UserRepo`, `DeptRepo`, `StudentMapper`, `PasswordEncoder` |
| `MarksServiceImpl` | Service | `MarksRepo`, `StudentRepo`, `CourseRepo`, `MarksMapper` |
| `JwtUtils` | Component | `UserDetailsImpl` |
| `AuthTokenFilter` | Filter | `JwtUtils`, `UserDetailsServiceImpl` |
| `SecurityConfig` | Configuration | `UserDetailsServiceImpl`, `AuthEntryPointJwt`, `AuthTokenFilter` |

---

## 4. Deployment Guide

### Prerequisites
- Java 21+ JDK
- Maven 3.8+
- MySQL 8.x

### Step 1: Build the Production JAR

```bash
mvn clean package -DskipTests
# Output: target/student-management-0.0.1-SNAPSHOT.jar
```

### Step 2: Configure Production Properties

Create a production `application.properties` or set environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://<DB_HOST>:3306/student_management_db?useSSL=true
export SPRING_DATASOURCE_USERNAME=<DB_USER>
export SPRING_DATASOURCE_PASSWORD=<DB_PASS>
export APP_JWT_SECRET=<YOUR_256_BIT_HEX_KEY>
export APP_JWT_EXPIRATION_MS=86400000
export APP_UPLOAD_DIR=/var/app/uploads
```

### Step 3: Run the Application

```bash
java -jar target/student-management-0.0.1-SNAPSHOT.jar \
  --spring.config.location=file:/etc/student-management/application.properties
```

### Step 4: Setup MySQL Database

```sql
CREATE DATABASE student_management_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'smuser'@'%' IDENTIFIED BY '<PASSWORD>';
GRANT ALL PRIVILEGES ON student_management_db.* TO 'smuser'@'%';
FLUSH PRIVILEGES;
```

### Step 5: Verify

```bash
curl http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@studentmanagement.com","password":"admin123"}'
```

---

## 5. Interview Questions & Answers

### Q1: Why did you choose JWT over session-based authentication?
**A:** JWT is stateless — the server does not need to store session data. This makes it horizontally scalable (any server instance can validate any token), and ideal for REST APIs consumed by mobile apps and SPAs. The token contains the user's role so authorization decisions happen without a DB hit on every request.

---

### Q2: How does Spring Security integrate with JWT in this project?
**A:** We override the `OncePerRequestFilter` (`AuthTokenFilter`) to intercept every request, extract the `Authorization: Bearer <token>` header, validate the token with `JwtUtils`, load the `UserDetails` from `UserDetailsServiceImpl`, and register a `UsernamePasswordAuthenticationToken` in `SecurityContextHolder`. Spring Security's `AuthorizationFilter` then checks the registered roles against the method/URL access rules in `SecurityConfig`.

---

### Q3: What is the difference between `@ManyToOne` and `@OneToMany`?
**A:** `@ManyToOne` is placed on the owning side (the FK column lives in this entity's table). `@OneToMany` is placed on the inverse/parent side, usually mapped with `mappedBy`. Example: `Student` has `@ManyToOne` to `Department`; if `Department` needs to navigate to its students, it uses `@OneToMany(mappedBy = "department")`.

---

### Q4: Why did you use Constructor Injection instead of Field Injection?
**A:** Constructor injection enforces required dependencies at object creation, making the class testable without a Spring context (you can just `new ServiceImpl(mockRepo, ...)`). It also makes the dependency graph explicit and supports immutability (`final` fields). `@Autowired` field injection hides dependencies and makes unit testing harder.

---

### Q5: Explain the DTO pattern and why you never expose entities directly.
**A:** Entities are internal persistence models tightly coupled to the database schema. Exposing them directly through REST responses leaks internal structure, can cause infinite recursion with bidirectional relationships (e.g., `Student → Course → Student`), and makes it impossible to add/remove fields without breaking the API contract. DTOs are clean data transfer objects that define exactly what the client sees.

---

### Q6: How does `@Transactional` work and when do you use `readOnly = true`?
**A:** `@Transactional` wraps the method in a database transaction — changes are committed on success and rolled back on exception. `readOnly = true` tells Hibernate to use a read-only `FlushMode.NEVER`, which prevents Hibernate from dirty-checking entities, improving performance for read operations (no snapshot comparison needed at commit).

---

### Q7: How does the global exception handler work?
**A:** `@RestControllerAdvice` makes the class a global interceptor for exceptions thrown by any `@RestController`. Each `@ExceptionHandler` method handles a specific exception type and returns a `ResponseEntity<ApiResponse<T>>` with the appropriate HTTP status code and consistent JSON structure.

---

### Q8: How does CGPA get updated automatically when marks are uploaded?
**A:** In `MarksServiceImpl.uploadMarks()`, after saving the marks entity, we call `marksRepository.calculateGpaByStudentId()` which executes `SELECT AVG(m.gpa) FROM Marks m WHERE m.student.id = :studentId`. The result is written back to `student.setCgpa()` and saved. This keeps CGPA always in sync.

---

### Q9: What is the difference between `@OneToOne(cascade = CascadeType.ALL)` and without cascade?
**A:** `CascadeType.ALL` propagates all JPA lifecycle events (persist, merge, remove, refresh, detach) from the parent to the child. In our case, `Student` has `@OneToOne(cascade = CascadeType.ALL)` to `User`, so deleting a `Student` automatically deletes the associated `User` credentials — preventing orphaned accounts.

---

### Q10: How is pagination implemented in this project?
**A:** We use Spring Data's `Pageable` interface. The controller accepts `page`, `size`, `sortBy`, and `sortDir` query params, constructs a `PageRequest.of(page, size, sort)`, and passes it to the repository's `Page<Student> searchAndFilterStudents(..., Pageable pageable)` JPQL query. The result `Page<Student>` is mapped to `Page<StudentResponse>` via the mapper.

---

### Q11: Why use `@Builder.Default` on the `students` Set in `Course`?
**A:** Lombok's `@Builder` initializes collection fields to `null` by default, causing a `NullPointerException` when you try to add to `course.getStudents()`. `@Builder.Default` instructs Lombok to initialize the field to `new HashSet<>()` even when using the builder pattern.

---

### Q12: How does JPA Auditing work for `createdDate` and `updatedDate`?
**A:** We annotate `BaseEntity` with `@MappedSuperclass` and `@EntityListeners(AuditingEntityListener.class)`. Fields are annotated with `@CreatedDate` and `@LastModifiedDate`. The application class is annotated with `@EnableJpaAuditing` which activates the auditing infrastructure. Spring automatically populates these fields on persist/merge.

---

### Q13: What is the Many-to-Many relationship between Course and Student, and how is it mapped?
**A:** A course can have many enrolled students and a student can be enrolled in many courses. It is mapped using `@ManyToMany` on `Course` with a `@JoinTable` named `course_students`. The join table has `course_id` and `student_id` columns as a composite PK.

---

### Q14: How does Swagger JWT authorization work?
**A:** In `OpenApiConfig`, we define a `SecurityScheme` of type `HTTP` with scheme `bearer` and `bearerFormat` `JWT`. We add a global `SecurityRequirement` referencing this scheme. This causes Swagger UI to display the 🔒 Authorize button, where the user pastes their JWT. Swagger then sends `Authorization: Bearer <token>` automatically with all requests.

---

### Q15: What HTTP status codes does your API return?
**A:** `200 OK` for successful reads/updates/deletes, `201 Created` for POST (create) operations, `400 Bad Request` for validation failures, `401 Unauthorized` for invalid/missing tokens, `403 Forbidden` for insufficient role access, `404 Not Found` for missing resources, `409 Conflict` for duplicate records (email/roll number), `500 Internal Server Error` for unhandled exceptions.

---

### Q16: How does the CSV export work?
**A:** In `StudentServiceImpl.exportStudentsToCsv()`, all students are loaded, converted to `StudentResponse` DTOs, then written to a `StringWriter` using `OpenCSV`'s `CSVWriter`. The result is returned as a `byte[]` from the controller with `Content-Type: text/csv` and `Content-Disposition: attachment; filename=students.csv` headers.

---

### Q17: How does file upload for student photos work?
**A:** `StudentController` accepts `MultipartFile` via `@RequestParam`. `FileUploadUtil.saveFile()` creates the upload directory if missing, generates a UUID-based filename (to prevent collisions), copies the file stream to the target path, and returns the filename. The student's `photo` field is updated with the path `/uploads/<filename>`.

---

### Q18: What is BCrypt and why is it used for password hashing?
**A:** BCrypt is an adaptive password hashing function that incorporates a salt and a configurable work factor. The salt prevents rainbow table attacks. The work factor (cost) can be increased over time to keep pace with hardware improvements. Spring Security's `BCryptPasswordEncoder` handles both encoding and `matches()` verification automatically.

---

### Q19: Explain the difference between `@RestController` and `@Controller`.
**A:** `@RestController` = `@Controller` + `@ResponseBody`. It serializes the return value of all methods directly to the HTTP response body as JSON (via Jackson). `@Controller` is used for server-side rendering (Thymeleaf, etc.) where methods return view names. For a REST API, `@RestController` is always the right choice.

---

### Q20: How would you secure this API in production?
**A:** 1) Use HTTPS (TLS) termination at the load balancer/nginx level. 2) Rotate JWT secrets and use a proper secrets manager (AWS Secrets Manager, Vault). 3) Set `spring.jpa.show-sql=false`. 4) Enable rate limiting (via Spring Cloud Gateway or a proxy). 5) Implement token refresh with short-lived access tokens and longer-lived refresh tokens. 6) Configure strict CORS policies. 7) Add audit logging for sensitive operations. 8) Enable Spring Security's content-security-policy headers.

---

### Q21: What is the role of `AuthEntryPointJwt`?
**A:** It implements `AuthenticationEntryPoint`, which Spring Security calls when a request reaches a secured endpoint without valid authentication. Instead of returning a default HTML 401 page, we write a consistent `ApiResponse` JSON object with `success: false` and a descriptive message, matching our API's standard error format.

---

### Q22: Why is `SessionCreationPolicy.STATELESS` important?
**A:** Setting session policy to `STATELESS` tells Spring Security to never create or use HTTP sessions. This enforces the stateless REST API contract — every request must carry its own authentication token. Without this, Spring might create `JSESSIONID` cookies, which is incompatible with JWT-based auth and client-independent deployments.

---

### Q23: How does Hibernate's `FetchType.LAZY` help performance?
**A:** `LAZY` loading defers the SQL query for associated entities until they are actually accessed. For example, `Student.department` is `LAZY`, so fetching a student page does not join the `departments` table unless `getDepartment()` is called. This reduces unnecessary JOINs and data transfer, especially in list queries. We use `JOIN FETCH` in custom JPQL queries when we know we need the association.

---

### Q24: How are tests structured in this project?
**A:** We have two test layers: 1) **Unit tests** (`MarksServiceImplTest`) using JUnit 5 + Mockito with `@ExtendWith(MockitoExtension.class)`, real mappers, and mocked repositories. These run in milliseconds with no Spring context. 2) **Integration tests** (`StudentControllerTest`) using `@SpringBootTest + @AutoConfigureMockMvc + @ActiveProfiles("test")`, which boot the full Spring context with an H2 in-memory database to verify the full request–response cycle.

---

### Q25: What would you add if this were to go to production?
**A:** 1) Refresh token support (separate long-lived refresh tokens). 2) Redis for token blacklisting on logout. 3) Spring Cloud Gateway for rate limiting and centralized auth. 4) Flyway/Liquibase for versioned database migrations instead of `ddl-auto=update`. 5) Actuator endpoints for health checks and metrics. 6) Spring Batch for bulk student CSV imports. 7) Email notifications on attendance drops below threshold. 8) Comprehensive Audit Log entity for tracking all sensitive data changes.

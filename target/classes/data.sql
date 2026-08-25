-- Seed Data for Student Management System
-- Idempotent: INSERT IGNORE makes re-runs safe. Passwords: admin123 / faculty123 / student123
-- NOTE: Use '--' comments only. '#' comments are not parsed by Spring's SQL script runner
-- and will silently break the first statement in this file.

-- 1. Insert Departments
INSERT IGNORE INTO departments (code, name, created_date, updated_date) VALUES
('CS', 'Computer Science & Engineering', NOW(), NOW()),
('EE', 'Electrical & Electronics Engineering', NOW(), NOW()),
('ME', 'Mechanical Engineering', NOW(), NOW());

-- Resolve department IDs regardless of insertion order on existing databases
SET @cs_id   = (SELECT id FROM departments WHERE code = 'CS');
SET @ee_id   = (SELECT id FROM departments WHERE code = 'EE');

-- 2. Insert Users
INSERT IGNORE INTO users (email, password, role, created_date, updated_date) VALUES
('admin@studentmanagement.com',   '$2y$10$TR9ZiDm3Lv9egfCaZTM/u.ZNxmQI.c3SAiKmAqpIwhfDhlUZtYQ/G', 'ROLE_ADMIN',    NOW(), NOW()),
('faculty@studentmanagement.com', '$2y$10$2KHLbvyawAwsUNqFj8UtoOti.wIExhSeTVRj8t2KdbzH29Vt9rk.C', 'ROLE_FACULTY',  NOW(), NOW()),
('student@studentmanagement.com', '$2y$10$wggl/raKCilWYuguMB3x9u9CBcM1KGr2fQ3mG1M5ZAopWcnVpOwd6', 'ROLE_STUDENT',  NOW(), NOW());

SET @admin_user_id   = (SELECT id FROM users WHERE email = 'admin@studentmanagement.com');
SET @faculty_user_id = (SELECT id FROM users WHERE email = 'faculty@studentmanagement.com');
SET @student_user_id = (SELECT id FROM users WHERE email = 'student@studentmanagement.com');

-- 3. Insert Faculty Profile (idempotent by unique email)
INSERT IGNORE INTO faculty (user_id, name, email, phone, qualification, department_id, created_date, updated_date)
VALUES (@faculty_user_id, 'Dr. Alan Turing', 'faculty@studentmanagement.com', '+1234567890', 'Ph.D. in Computer Science', @cs_id, NOW(), NOW());

SET @faculty_profile_id = (SELECT id FROM faculty WHERE email = 'faculty@studentmanagement.com');

-- 4. Insert Student Profile
INSERT IGNORE INTO students (user_id, roll_number, name, email, phone, dob, gender, address, department_id, semester, cgpa, status, created_date, updated_date)
VALUES (@student_user_id, 'CS-2026-001', 'John Doe', 'student@studentmanagement.com', '+1987654321', '2004-05-15', 'MALE', '123 Main St, Tech City', @cs_id, 4, 3.8, 'ACTIVE', NOW(), NOW());

SET @student_profile_id = (SELECT id FROM students WHERE roll_number = 'CS-2026-001');

-- 5. Insert Courses
INSERT IGNORE INTO courses (course_code, course_name, credits, semester, faculty_id, created_date, updated_date) VALUES
('CS101', 'Introduction to Computer Science', 4, 1, @faculty_profile_id, NOW(), NOW()),
('CS302', 'Database Management Systems', 3, 4, @faculty_profile_id, NOW(), NOW()),
('EE201', 'Basic Electrical Engineering', 4, 2, NULL, NOW(), NOW());

SET @course_cs101_id = (SELECT id FROM courses WHERE course_code = 'CS101');
SET @course_cs302_id = (SELECT id FROM courses WHERE course_code = 'CS302');
SET @course_ee201_id = (SELECT id FROM courses WHERE course_code = 'EE201');

-- 6. Enroll John Doe in both CS courses (idempotent via composite primary key)
INSERT IGNORE INTO course_students (course_id, student_id) VALUES
(@course_cs101_id, @student_profile_id),
(@course_cs302_id, @student_profile_id);

-- 7. Insert Attendance Records (For John Doe)
INSERT IGNORE INTO attendance (student_id, course_id, date, status, created_date, updated_date) VALUES
(@student_profile_id, @course_cs302_id, '2026-07-06', 'PRESENT', NOW(), NOW()),
(@student_profile_id, @course_cs302_id, '2026-07-07', 'PRESENT', NOW(), NOW()),
(@student_profile_id, @course_cs302_id, '2026-07-08', 'ABSENT', NOW(), NOW()),
(@student_profile_id, @course_cs101_id, '2026-07-06', 'PRESENT', NOW(), NOW()),
(@student_profile_id, @course_cs101_id, '2026-07-07', 'LATE', NOW(), NOW());

-- 8. Insert Marks (For John Doe)
INSERT IGNORE INTO marks (student_id, course_id, internal_marks, external_marks, total_marks, grade, gpa, created_date, updated_date) VALUES
(@student_profile_id, @course_cs302_id, 35.0, 52.0, 87.0, 'B', 3.0, NOW(), NOW()),
(@student_profile_id, @course_cs101_id, 38.0, 55.0, 93.0, 'A', 4.0, NOW(), NOW());

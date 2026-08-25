package com.studentmanagement.service;

import com.studentmanagement.dto.response.AdminDashboardResponse;
import com.studentmanagement.dto.response.FacultyDashboardResponse;
import com.studentmanagement.dto.response.StudentDashboardResponse;

public interface DashboardService {
    AdminDashboardResponse getAdminDashboard();
    StudentDashboardResponse getStudentDashboard(Long studentId);
    FacultyDashboardResponse getFacultyDashboard(Long facultyId);
}

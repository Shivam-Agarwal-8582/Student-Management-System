package com.studentmanagement.service;

import com.studentmanagement.dto.request.AttendanceRequest;
import com.studentmanagement.dto.response.AttendanceResponse;

import java.util.List;

public interface AttendanceService {
    AttendanceResponse markAttendance(AttendanceRequest attendanceRequest);
    List<AttendanceResponse> getAttendanceByStudent(Long studentId);
    Double getAttendancePercentage(Long studentId);
    Double getAttendancePercentageByCourse(Long studentId, Long courseId);
    List<AttendanceResponse> getMonthlyAttendanceReport(Long studentId, int year, int month);
}

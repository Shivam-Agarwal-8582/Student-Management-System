package com.studentmanagement.service;

import com.studentmanagement.dto.request.MarksRequest;
import com.studentmanagement.dto.response.MarksResponse;

import java.util.List;

public interface MarksService {
    MarksResponse uploadMarks(MarksRequest marksRequest);
    List<MarksResponse> getMarksByStudent(Long studentId);
    Double calculateGpa(Long studentId);
    List<MarksResponse> getSemesterResult(Long studentId, Integer semester);
}

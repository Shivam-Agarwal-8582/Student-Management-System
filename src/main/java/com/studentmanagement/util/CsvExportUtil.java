package com.studentmanagement.util;

import com.opencsv.CSVWriter;
import com.studentmanagement.dto.response.StudentResponse;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

public class CsvExportUtil {

    public static void writeStudentsToCsv(Writer writer, List<StudentResponse> students) throws IOException {
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Roll Number", "Name", "Email", "Phone", "DOB", "Gender", "Address", "Department Code", "Department Name", "Semester", "CGPA", "Status"};
            csvWriter.writeNext(header);

            for (StudentResponse student : students) {
                String[] data = {
                        String.valueOf(student.getId()),
                        student.getRollNumber(),
                        student.getName(),
                        student.getEmail(),
                        student.getPhone(),
                        student.getDob() != null ? String.valueOf(student.getDob()) : "",
                        student.getGender(),
                        student.getAddress() != null ? student.getAddress() : "",
                        student.getDepartmentCode() != null ? student.getDepartmentCode() : "",
                        student.getDepartmentName() != null ? student.getDepartmentName() : "",
                        String.valueOf(student.getSemester()),
                        student.getCgpa() != null ? String.valueOf(student.getCgpa()) : "N/A",
                        student.getStatus()
                };
                csvWriter.writeNext(data);
            }
        }
    }
}

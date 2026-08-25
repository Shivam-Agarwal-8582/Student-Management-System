package com.studentmanagement.util;

import com.studentmanagement.dto.response.StudentResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public class ExcelExportUtil {

    public static void exportStudentsToExcel(OutputStream outputStream, List<StudentResponse> students) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Students");

            // Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            // Headers
            String[] headers = {"ID", "Roll Number", "Name", "Email", "Phone", "DOB", "Gender", "Address", "Department Code", "Department Name", "Semester", "CGPA", "Status"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data Rows
            int rowIdx = 1;
            for (StudentResponse student : students) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(student.getId());
                row.createCell(1).setCellValue(student.getRollNumber());
                row.createCell(2).setCellValue(student.getName());
                row.createCell(3).setCellValue(student.getEmail());
                row.createCell(4).setCellValue(student.getPhone());
                row.createCell(5).setCellValue(student.getDob() != null ? student.getDob().toString() : "");
                row.createCell(6).setCellValue(student.getGender());
                row.createCell(7).setCellValue(student.getAddress() != null ? student.getAddress() : "");
                row.createCell(8).setCellValue(student.getDepartmentCode() != null ? student.getDepartmentCode() : "");
                row.createCell(9).setCellValue(student.getDepartmentName() != null ? student.getDepartmentName() : "");
                row.createCell(10).setCellValue(student.getSemester());
                row.createCell(11).setCellValue(student.getCgpa() != null ? student.getCgpa() : 0.0);
                row.createCell(12).setCellValue(student.getStatus());
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
        }
    }
}

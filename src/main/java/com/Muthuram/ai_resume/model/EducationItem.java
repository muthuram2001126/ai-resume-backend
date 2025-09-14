package com.Muthuram.ai_resume.model;



import lombok.Data;

@Data
public class EducationItem {
    private String institution;
    private String degree;        // e.g., BE CSE
    private String location;      // optional
    private String period;        // e.g., 2020 - 2024
    private String gradeLabel;    // e.g., CGPA / Percentage
    private String gradeValue;    // e.g., 8.83 / 87.83%
}


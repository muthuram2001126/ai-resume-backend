package com.Muthuram.ai_resume.model;

import lombok.Data;

import java.util.List;

@Data
public class ExperienceItem {
    private String company;
    private String role;
    private String location;
    private String period; // e.g., Aug 2024 - Current
    private List<String> bullets;
}

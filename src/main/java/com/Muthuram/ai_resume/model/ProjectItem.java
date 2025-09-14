package com.Muthuram.ai_resume.model;

import lombok.Data;

import java.util.List;

@Data
public class ProjectItem {
    private String name;
    private String link;           // optional
    private List<String> bullets;
}

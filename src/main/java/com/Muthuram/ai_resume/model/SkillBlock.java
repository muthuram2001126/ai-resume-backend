package com.Muthuram.ai_resume.model;

import lombok.Data;

import java.util.List;

@Data
public class SkillBlock {
    private String title;          // e.g., Programming Languages, Web Technologies, Tools
    private List<String> items;    // e.g., [Java, C/C++, SQL]
}

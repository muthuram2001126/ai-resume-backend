package com.Muthuram.ai_resume.model;

import lombok.Data;

import java.util.List;

@Data
public class ResumeContent {
    private Header header;
    private String summary;
    private List<EducationItem> education;
    private List<SkillBlock> skills;
    private List<ExperienceItem> experience;
    private List<ProjectItem> projects;
    private List<String> achievements;
    private List<String> certifications;
}

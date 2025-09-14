package com.Muthuram.ai_resume.service;

import com.Muthuram.ai_resume.model.ResumeContent;
import com.Muthuram.ai_resume.pdf.PdfResumeRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ResumeService {

    private final TextExtractionService extractionService;
    private final GeminiService geminiService;
    private final PdfResumeRenderer renderer;

    public ResumeService(TextExtractionService extractionService,
                         GeminiService geminiService,
                         PdfResumeRenderer renderer) {
        this.extractionService = extractionService;
        this.geminiService = geminiService;
        this.renderer = renderer;
    }

    @Value("${resume.storage-dir}")
    private String storageDir;

    public File generate(MultipartFile resumeFile,
                         String jobDescription,
                         String extraInfo,
                         String desiredFilename) throws Exception {

        Files.createDirectories(Path.of(storageDir));

        String rawResume = extractionService.extractText(resumeFile);
        ResumeContent content = geminiService.buildStructuredResume(rawResume, jobDescription, extraInfo);

        String safeName = (desiredFilename == null || desiredFilename.isBlank())
                ? ("resume_" + System.currentTimeMillis())
                : desiredFilename.replaceAll("[^a-zA-Z0-9._-]", "_");

        Path out = Path.of(storageDir, safeName + ".pdf");
        renderer.render(content, out);

        return out.toFile();
    }

    public File fetch(String filename) {
        Path p = Path.of(storageDir, filename);
        File f = p.toFile();
        return (f.exists() && f.isFile()) ? f : null;
    }
}

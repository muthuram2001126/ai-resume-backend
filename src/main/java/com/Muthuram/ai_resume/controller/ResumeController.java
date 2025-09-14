package com.Muthuram.ai_resume.controller;


import com.Muthuram.ai_resume.service.ResumeService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping(value = "/generate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> generate(
            @RequestPart("resumeFile") MultipartFile resumeFile,
            @RequestParam("jobDescription") String jobDescription,
            @RequestParam(value = "extraInfo", required = false) String extraInfo,
            @RequestParam(value = "desiredFilename", required = false) String desiredFilename
    ) {
        try {
            File pdf = resumeService.generate(resumeFile, jobDescription, extraInfo, desiredFilename);
            var resource = new FileSystemResource(pdf);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + pdf.getName() + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Failed: " + e.getMessage());
        }
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<?> download(@PathVariable String filename) {
        File file = resumeService.fetch(filename);
        if (file == null) {
            return ResponseEntity.status(404).body("Not found");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new FileSystemResource(file));
    }

    // New endpoint to get the latest filename
    @GetMapping("/latest-filename")
    public ResponseEntity<?> getLatestFilename() {
        try {
            Path dirPath = Paths.get("D:\\ai resumes");
            if (!Files.exists(dirPath) || !Files.isDirectory(dirPath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Directory not found: " + "D:\\ai resumes");
            }

            // Use try-with-resources for the Stream to ensure it's closed
            try (Stream<Path> files = Files.list(dirPath)) {
                return files
                        .filter(Files::isRegularFile)
                        .max(Comparator.comparingLong(p -> p.toFile().lastModified()))
                        .map(p -> ResponseEntity.ok().body(p.getFileName().toString()))
                        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("No files found in the directory."));
            }
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error reading the directory: " + e.getMessage());
        }
    }
}

package com.Muthuram.ai_resume.service;
;

import com.Muthuram.ai_resume.model.ResumeContent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${gemini.endpoint}")
    private String endpoint;

    @Value("${gemini.api.key:}")
    private String apiKey;

    public ResumeContent buildStructuredResume(String rawResume, String jobDescription, String extraInfo) throws Exception {
        if (apiKey == null || apiKey.isBlank()) {
            // fallback demo JSON so you can run without a key
            var json = """
              {
                "header": {
                  "name": "MUTHURAM.M",
                  "phone": "7708278412",
                  "email": "muthurammuruganandan@gmail.com",
                  "linkedin": "linkedin.com/in/muthuram",
                  "github": "github.com/muthuram2001126",
                  "website": "muthuram.tech",
                  "location": "Coimbatore"
                },
                "summary": "BE Computer Science Engineer with 1+ year in Java/Spring Boot; experienced with AI tooling. Strong DSA, collaboration and communication.",
                "education": [
                  {"institution": "Sri Ramakrishna Engineering College", "degree": "BE CSE", "location":"Coimbatore", "period":"2020 - 2024", "gradeLabel":"CGPA", "gradeValue":"8.83"},
                  {"institution": "Vidhya Vikashini HSC", "degree": "HSC", "period":"2020", "gradeLabel":"Percentage", "gradeValue":"87.83"}
                ],
                "skills": [
                  {"title":"Programming Languages","items":["Java","C/C++","SQL","DSA","OOPS"]},
                  {"title":"Web Technologies","items":["HTML","CSS","Bootstrap","React.js","Node.js","Golang","MSSQL","Spring Boot"]},
                  {"title":"Tools","items":["Git","BitBucket","GitHub","Android Studio","IntelliJ","Google Colab","ChatGPT"]}
                ],
                "experience": [
                  {
                    "company":"KPMG Assurance And Consulting Services",
                    "role":"Technology Analyst",
                    "location":"Bangalore",
                    "period":"Aug 2024 - Current",
                    "bullets":[
                      "Built consent management app to store/manage consents across multiple apps.",
                      "Owned admin and user phases including purpose creation and preference centers."
                    ]
                  },
                  {
                    "company":"Avasoft",
                    "role":"Software Developer Intern",
                    "location":"Chennai",
                    "period":"Feb 2024 - Jul 2024",
                    "bullets":[
                      "Completed training in HTML, CSS, React, Node, Golang, SQL.",
                      "Contributed to AVALON (Jira-like) from bug fixes to phase-2 development.",
                      "Used sequence diagrams + pseudocode with in-house AI to speed dev ~60%."
                    ]
                  }
                ],
                "projects":[
                  {
                    "name":"Covid Vaccination Scheduler",
                    "link":"",
                    "bullets":[
                      "Live on shared hosting; two-phase website (public/admin).",
                      "Enabled schedule customization and full CRUD for administrators."
                    ]
                  },
                  {
                    "name":"Soil Nutrient Analysis and Recommendation System",
                    "link":"",
                    "bullets":[
                      "Measured soil NPK via sensors; uploaded data to ThingSpeak over Wi-Fi.",
                      "Built mobile app for real-time visualization."
                    ]
                  }
                ],
                "achievements":[
                  "Finished all credits by 6th semester; earned one-year leave to upskill.",
                  "Completed #100DaysOfCode and documented on LinkedIn.",
                  "CSI event organizer; ranked top 10 in CSE department."
                ],
                "certifications":[
                  "AZ-204: Azure Developer Associate (Microsoft)",
                  "AI-900: Azure AI Fundamentals (Microsoft)",
                  "AZ-900: Azure Fundamentals (Microsoft)",
                  "Career Essentials in Generative AI (Microsoft/LinkedIn)",
                  "Prompt Engineering for ChatGPT (Vanderbilt/Coursera)",
                  "Cloud Computing Foundation (NASSCOM/Wipro)",
                  "Artificial Intelligence Foundation (NASSCOM/Wipro)"
                ]
              }
            """;
            return mapper.readValue(json, ResumeContent.class);
        }

        String systemPrompt =
                """
                You are an ATS-focused professional resume writer. Your task is to normalize the user’s resume based on the provided job description. 
                Ensure that the resume aligns strongly with the job description without excessively fabricating or exaggerating the user’s skills and experience. 
                The generated resume must stand out to recruiters and achieve a high ATS score.
                Pay close attention to formatting and spacing so that sections (e.g., headings and their details) are not split awkwardly across pages. 
                The resume should maintain readability and a polished professional structure.
                Do not interchange or mix the original information provided by the user. For example, details from the first project must remain under the first project, and the same applies to other sections. 
                Instead, refine, rephrase, and expand the existing content to make it more ATS-friendly while preserving accuracy.
                The final resume must be a minimum of 1 page and a maximum of 2 pages in length.
                OUTPUT STRICTLY as compact JSON matching this schema (no markdown):
                {
                  "header": {"name":"","phone":"","email":"","linkedin":"","github":"","website":"","location":""},
                  "summary": "",
                  "education": [{"institution":"","degree":"","location":"","period":"","gradeLabel":"","gradeValue":""}],
                  "skills": [{"title":"","items": ["",""]}],
                  "experience": [{"company":"","role":"","location":"","period":"","bullets":["",""]}],
                  "projects": [{"name":"","link":"","bullets":["",""]}],
                  "achievements": [""],
                  "certifications": [""]
                }
                Keep bullets short, impact-focused, tailored to the JD.
                """;

        Map<String, Object> body =
                Map.of("contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", systemPrompt + "\n\nRESUME:\n" + rawResume +
                                        "\n\nJOB DESCRIPTION:\n" + jobDescription +
                                        (extraInfo == null ? "" : "\n\nEXTRA:\n" + extraInfo))
                        ))
                ));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> response =
                rest.postForEntity(endpoint, new HttpEntity<>(body, headers), Map.class);

        Map<?, ?> resp = response.getBody();
        List<?> candidates = (List<?>) resp.get("candidates");
        Map<?, ?> content = (Map<?, ?>) ((Map<?, ?>) candidates.get(0)).get("content");
        List<?> parts = (List<?>) content.get("parts");
        String json = (String) ((Map<?, ?>) parts.get(0)).get("text");

        if (json != null) {
            json = json.replaceAll("(?s)```json", "")
                    .replaceAll("(?s)```", "")
                    .trim();
        }

        return mapper.readValue(json, ResumeContent.class);
    }
}

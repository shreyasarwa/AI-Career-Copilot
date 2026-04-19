package com.careercopilot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    @Value("${ai.openai.api-key}")
    private String apiKey;

    @Value("${ai.openai.model}")
    private String model;

    @Value("${ai.openai.base-url}")
    private String baseUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    private boolean isDemoMode() {
        return apiKey == null || apiKey.isBlank() || "demo".equals(apiKey);
    }

    /**
     * Analyze a job description - extract intent, skills, hidden expectations
     */
    public Map<String, Object> analyzeJob(String rawDescription) {
        if (isDemoMode()) {
            return getDemoJobAnalysis(rawDescription);
        }

        String systemPrompt = """
            You are a senior engineer and career mentor. Read this job description and explain it in plain English.
            Strip away buzzwords and generic corporate language. Be specific about what the job actually involves day-to-day.

            Output strictly as JSON with these fields:
            {
              "title": "extracted job title",
              "company": "company name if found, otherwise 'Unknown'",
              "intent_summary": "2-3 sentences of what this role really is about, in plain human language",
              "required_skills": ["skill1", "skill2", "skill3"],
              "optional_skills": ["skill1", "skill2"],
              "hidden_expectations": "What they don't explicitly say but definitely want based on reading between the lines"
            }

            Be direct. No fluff. Keep the summary under 3 sentences.
            """;

        String response = callOpenAI(systemPrompt, rawDescription);
        try {
            return mapper.readValue(response, Map.class);
        } catch (Exception e) {
            return getDemoJobAnalysis(rawDescription);
        }
    }

    /**
     * Evaluate match between user profile and job requirements
     */
    public Map<String, Object> evaluateMatch(String userProfile, String jobAnalysisJson) {
        if (isDemoMode()) {
            return getDemoMatchResult();
        }

        String systemPrompt = """
            You are evaluating a candidate's profile against a parsed job specification.
            Be extremely objective — avoid false positivity. Calculate a match score between 0 and 100
            based on core skill overlap and career trajectory alignment.

            Provide a 2-3 sentence match_reasoning explaining why they are or aren't a fit.
            Categorize skills into satisfied, partial, and missing.

            Output strictly as JSON:
            {
              "match_score": 78,
              "match_reasoning": "Explanation here...",
              "skill_gaps": [
                {"skill": "React", "status": "SATISFIED"},
                {"skill": "Spring Boot", "status": "PARTIAL"},
                {"skill": "Kubernetes", "status": "MISSING"}
              ]
            }
            """;

        String userMessage = "User Profile:\n" + userProfile + "\n\nJob Requirements:\n" + jobAnalysisJson;
        String response = callOpenAI(systemPrompt, userMessage);
        try {
            return mapper.readValue(response, Map.class);
        } catch (Exception e) {
            return getDemoMatchResult();
        }
    }

    /**
     * Generate a tailored resume for a specific job
     */
    public Map<String, Object> tailorResume(String userProfile, String jobAnalysisJson) {
        if (isDemoMode()) {
            return getDemoTailoredResume();
        }

        String systemPrompt = """
            You are an expert resume writer and ATS optimization specialist.
            Given the candidate's profile and the target job's requirements, produce a tailored resume that:
            1. Reorders experience to highlight relevant work first
            2. Adds job-specific keywords naturally into descriptions
            3. Quantifies achievements where possible
            4. Stays honest — never fabricate experience

            Output strictly as JSON:
            {
              "content": "Full resume in clean markdown format",
              "highlights": ["Changed X to emphasize Y", "Added keyword Z"]
            }
            """;

        String userMessage = "User Profile:\n" + userProfile + "\n\nTarget Job:\n" + jobAnalysisJson;
        String response = callOpenAI(systemPrompt, userMessage);
        try {
            return mapper.readValue(response, Map.class);
        } catch (Exception e) {
            return getDemoTailoredResume();
        }
    }

    /**
     * Generate rejection feedback
     */
    public Map<String, Object> generateFeedback(String role, String company, String stage, String notes, String userProfile) {
        if (isDemoMode()) {
            return getDemoFeedback(role, stage);
        }

        String systemPrompt = """
            The user just received a rejection. Your job is to give blunt, practical advice.
            Do not be overly sentimental or fake-positive. Explain what likely went wrong and
            provide exactly one concrete thing they should do for the next application.
            Keep it under 4 sentences.

            Output as JSON:
            {
              "blunt_insight": "What likely went wrong",
              "next_steps": "One specific action to take"
            }
            """;

        String userMessage = String.format(
            "Role: %s at %s\nStage: %s\nNotes: %s\nProfile: %s",
            role, company, stage, notes, userProfile
        );

        String response = callOpenAI(systemPrompt, userMessage);
        try {
            return mapper.readValue(response, Map.class);
        } catch (Exception e) {
            return getDemoFeedback(role, stage);
        }
    }

    private String callOpenAI(String systemPrompt, String userMessage) {
        try {
            Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", userMessage)
                ),
                "temperature", 0.3,
                "response_format", Map.of("type", "json_object")
            );

            String jsonBody = mapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode root = mapper.readTree(response.body());
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            throw new RuntimeException("OpenAI API call failed: " + e.getMessage(), e);
        }
    }

    // ── Demo/Mock responses when no API key is configured ──

    private Map<String, Object> getDemoJobAnalysis(String rawDesc) {
        String title = "Senior Software Engineer";
        String company = "TechCorp";

        // Try to extract title/company from raw description
        if (rawDesc != null && rawDesc.length() > 20) {
            String[] lines = rawDesc.split("\n");
            if (lines.length > 0) title = lines[0].trim();
            for (String line : lines) {
                String lower = line.toLowerCase();
                if (lower.contains("company") || lower.contains("about us") || lower.contains("at ")) {
                    company = line.replaceAll("(?i)(about|us|company|at|:)", "").trim();
                    if (company.length() > 2) break;
                }
            }
            if (company.length() < 2) company = "TechCorp";
        }

        return Map.of(
            "title", title.length() > 80 ? title.substring(0, 80) : title,
            "company", company.length() > 50 ? company.substring(0, 50) : company,
            "intent_summary", "This is a hands-on engineering role focused on building and scaling backend services. You'll spend most of your time writing code, reviewing PRs, and occasionally firefighting production issues. They want someone who can own features end-to-end without much hand-holding.",
            "required_skills", List.of("Java", "Spring Boot", "REST APIs", "SQL", "System Design"),
            "optional_skills", List.of("Kubernetes", "AWS", "React", "GraphQL"),
            "hidden_expectations", "They expect you to be comfortable with on-call rotations and to have opinions about architecture. The 'collaborative' language means lots of cross-team meetings. Experience with their specific tech stack matters more than they admit."
        );
    }

    private Map<String, Object> getDemoMatchResult() {
        return Map.of(
            "match_score", 72,
            "match_reasoning", "Your backend experience with Java and Spring Boot aligns well with the core requirements. However, the role expects deeper system design experience at scale, and your Kubernetes exposure is limited compared to what they likely need for their infrastructure work.",
            "skill_gaps", List.of(
                Map.of("skill", "Java", "status", "SATISFIED"),
                Map.of("skill", "Spring Boot", "status", "SATISFIED"),
                Map.of("skill", "REST APIs", "status", "SATISFIED"),
                Map.of("skill", "SQL", "status", "SATISFIED"),
                Map.of("skill", "System Design", "status", "PARTIAL"),
                Map.of("skill", "Kubernetes", "status", "MISSING"),
                Map.of("skill", "AWS", "status", "PARTIAL")
            )
        );
    }

    private Map<String, Object> getDemoTailoredResume() {
        return Map.of(
            "content", """
                # John Doe
                **Senior Software Engineer** | john.doe@email.com | San Francisco, CA

                ## Summary
                Backend engineer with 5+ years building high-throughput Java services. Experienced in Spring Boot microservices, REST API design, and SQL optimization. Proven track record of delivering production systems serving 10M+ requests/day.

                ## Experience

                ### Senior Backend Engineer — CloudScale Inc.
                *Jan 2022 – Present*
                - Designed and built order processing pipeline handling 2M+ transactions/day using Spring Boot and PostgreSQL
                - Reduced API latency by 40% through query optimization and caching strategies
                - Led migration from monolith to microservices architecture, improving deployment frequency 3x
                - Mentored 3 junior engineers through code reviews and pair programming sessions

                ### Software Engineer — DataFlow Systems
                *Jun 2019 – Dec 2021*
                - Built RESTful APIs serving 50+ internal and external consumers with 99.9% uptime
                - Implemented event-driven architecture using Kafka for real-time data processing
                - Wrote comprehensive integration tests reducing production bugs by 60%

                ## Skills
                Java, Spring Boot, PostgreSQL, REST APIs, Microservices, Docker, Git, Agile

                ## Education
                B.S. Computer Science — State University, 2019
                """,
            "highlights", List.of(
                "Reordered experience to lead with most relevant backend role",
                "Added quantified metrics (2M+ transactions, 40% latency reduction)",
                "Emphasized Spring Boot and API design keywords matching job requirements",
                "Removed frontend projects to keep focus on backend expertise"
            )
        );
    }

    private Map<String, Object> getDemoFeedback(String role, String stage) {
        String insight;
        String nextSteps;

        if ("INTERVIEW".equalsIgnoreCase(stage)) {
            insight = "At the interview stage, rejections usually come down to either system design depth or culture fit signals. For a " + role + " role, they likely found a candidate with more direct experience in their specific problem domain.";
            nextSteps = "Before your next system design interview, practice designing a system similar to the company's core product. Generic answers don't cut it at this stage.";
        } else {
            insight = "Getting filtered at the application stage for a " + role + " position usually means your resume didn't pass the ATS keyword match or a recruiter spent 6 seconds on it and didn't see an immediate fit. This is the most impersonal rejection — don't read too much into it.";
            nextSteps = "Tailor your resume summary to directly mirror the job's top 3 requirements. If they say 'distributed systems,' your resume should say 'distributed systems' — not 'scalable architectures.'";
        }

        return Map.of(
            "blunt_insight", insight,
            "next_steps", nextSteps
        );
    }
}

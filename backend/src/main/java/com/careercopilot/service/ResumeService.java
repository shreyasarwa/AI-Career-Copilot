package com.careercopilot.service;

import com.careercopilot.model.*;
import com.careercopilot.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ResumeService {

    private final JobTargetRepository jobRepo;
    private final JobAnalysisRepository analysisRepo;
    private final TailoredResumeRepository resumeRepo;
    private final UserRepository userRepo;
    private final AiService aiService;
    private final ObjectMapper mapper = new ObjectMapper();

    public ResumeService(JobTargetRepository jobRepo, JobAnalysisRepository analysisRepo,
                         TailoredResumeRepository resumeRepo, UserRepository userRepo,
                         AiService aiService) {
        this.jobRepo = jobRepo;
        this.analysisRepo = analysisRepo;
        this.resumeRepo = resumeRepo;
        this.userRepo = userRepo;
        this.aiService = aiService;
    }

    @Transactional
    public TailoredResume tailorResume(String jobId) {
        // Check if already tailored
        var existing = resumeRepo.findByJobTargetId(jobId);
        if (existing.isPresent()) {
            return existing.get();
        }

        JobTarget job = jobRepo.findById(jobId)
            .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));

        JobAnalysis analysis = analysisRepo.findByJobTargetId(jobId)
            .orElseThrow(() -> new RuntimeException("Analysis not found for job: " + jobId));

        String userProfile = getDefaultUserProfile();

        try {
            String analysisJson = mapper.writeValueAsString(Map.of(
                "title", job.getTitle(),
                "company", job.getCompanyName(),
                "required_skills", analysis.getRequiredSkills(),
                "intent_summary", analysis.getIntentSummary()
            ));

            Map<String, Object> result = aiService.tailorResume(userProfile, analysisJson);

            TailoredResume resume = new TailoredResume();
            resume.setJobTarget(job);
            resume.setContent((String) result.get("content"));
            resume.setHighlights(mapper.writeValueAsString(result.get("highlights")));
            resume.setIsAtsOptimized(true);

            return resumeRepo.save(resume);
        } catch (Exception e) {
            throw new RuntimeException("Failed to tailor resume: " + e.getMessage(), e);
        }
    }

    public TailoredResume getResume(String jobId) {
        return resumeRepo.findByJobTargetId(jobId)
            .orElseThrow(() -> new RuntimeException("No tailored resume found for job: " + jobId));
    }

    private String getDefaultUserProfile() {
        User user = userRepo.findById("default-user").orElse(null);
        if (user != null && user.getProfileData() != null) {
            return user.getProfileData();
        }
        return """
            {
              "name": "Job Seeker",
              "title": "Software Engineer",
              "experience_years": 4,
              "skills": ["Java", "Spring Boot", "React", "SQL", "Git", "REST APIs", "Docker"],
              "education": "B.S. Computer Science",
              "summary": "Full-stack engineer with 4 years building web applications and backend services."
            }
            """;
    }
}

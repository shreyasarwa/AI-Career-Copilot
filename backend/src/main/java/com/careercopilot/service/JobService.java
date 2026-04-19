package com.careercopilot.service;

import com.careercopilot.model.*;
import com.careercopilot.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class JobService {

    private final JobTargetRepository jobRepo;
    private final JobAnalysisRepository analysisRepo;
    private final UserRepository userRepo;
    private final AiService aiService;
    private final ObjectMapper mapper = new ObjectMapper();

    public JobService(JobTargetRepository jobRepo, JobAnalysisRepository analysisRepo,
                      UserRepository userRepo, AiService aiService) {
        this.jobRepo = jobRepo;
        this.analysisRepo = analysisRepo;
        this.userRepo = userRepo;
        this.aiService = aiService;
    }

    @Transactional
    public JobTarget submitJob(String rawDescription, String sourceUrl) {
        JobTarget job = new JobTarget();
        job.setRawDescription(rawDescription);
        job.setSourceUrl(sourceUrl);
        job.setStatus("ANALYZING");
        job = jobRepo.save(job);

        // Run AI analysis
        try {
            Map<String, Object> analysis = aiService.analyzeJob(rawDescription);
            job.setTitle((String) analysis.getOrDefault("title", "Untitled Role"));
            job.setCompanyName((String) analysis.getOrDefault("company", "Unknown"));

            // Create analysis entity
            JobAnalysis jobAnalysis = new JobAnalysis();
            jobAnalysis.setJobTarget(job);
            jobAnalysis.setIntentSummary((String) analysis.get("intent_summary"));
            jobAnalysis.setRequiredSkills(mapper.writeValueAsString(analysis.get("required_skills")));
            jobAnalysis.setOptionalSkills(mapper.writeValueAsString(analysis.get("optional_skills")));
            jobAnalysis.setHiddenExpectations((String) analysis.get("hidden_expectations"));

            // Evaluate match against user profile
            String userProfile = getDefaultUserProfile();
            String analysisJson = mapper.writeValueAsString(analysis);
            Map<String, Object> matchResult = aiService.evaluateMatch(userProfile, analysisJson);

            Object scoreObj = matchResult.get("match_score");
            int score = 0;
            if (scoreObj instanceof Integer) score = (Integer) scoreObj;
            else if (scoreObj instanceof Number) score = ((Number) scoreObj).intValue();

            jobAnalysis.setMatchScore(score);
            jobAnalysis.setMatchReasoning((String) matchResult.get("match_reasoning"));

            analysisRepo.save(jobAnalysis);

            // Save skill gaps
            List<Map<String, String>> gaps = (List<Map<String, String>>) matchResult.get("skill_gaps");
            if (gaps != null) {
                for (Map<String, String> gap : gaps) {
                    SkillGap sg = new SkillGap(gap.get("skill"), gap.get("status"));
                    sg.setJobAnalysis(jobAnalysis);
                    jobAnalysis.getSkillGaps().add(sg);
                }
            }
            analysisRepo.save(jobAnalysis);

            job.setAnalysis(jobAnalysis);
            job.setStatus("EVALUATED");
            jobRepo.save(job);

        } catch (Exception e) {
            job.setStatus("EVALUATED");
            job.setTitle("Could not parse title");
            jobRepo.save(job);
            e.printStackTrace();
        }

        return job;
    }

    public List<JobTarget> getAllJobs() {
        return jobRepo.findByUserIdOrderByCreatedAtDesc("default-user");
    }

    public JobTarget getJob(String jobId) {
        return jobRepo.findById(jobId)
            .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));
    }

    public JobAnalysis getAnalysis(String jobId) {
        return analysisRepo.findByJobTargetId(jobId)
            .orElseThrow(() -> new RuntimeException("Analysis not found for job: " + jobId));
    }

    private String getDefaultUserProfile() {
        User user = userRepo.findById("default-user").orElse(null);
        if (user != null && user.getProfileData() != null) {
            return user.getProfileData();
        }
        // Fallback default profile
        return """
            {
              "name": "Job Seeker",
              "title": "Software Engineer",
              "experience_years": 4,
              "skills": ["Java", "Spring Boot", "React", "SQL", "Git", "REST APIs", "Docker"],
              "education": "B.S. Computer Science",
              "summary": "Full-stack engineer with 4 years of experience building web applications and backend services."
            }
            """;
    }
}

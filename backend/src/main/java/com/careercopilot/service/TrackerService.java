package com.careercopilot.service;

import com.careercopilot.model.*;
import com.careercopilot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TrackerService {

    private final ApplicationTrackerRepository trackerRepo;
    private final JobTargetRepository jobRepo;
    private final UserRepository userRepo;
    private final AiService aiService;

    public TrackerService(ApplicationTrackerRepository trackerRepo, JobTargetRepository jobRepo,
                          UserRepository userRepo, AiService aiService) {
        this.trackerRepo = trackerRepo;
        this.jobRepo = jobRepo;
        this.userRepo = userRepo;
        this.aiService = aiService;
    }

    @Transactional
    public ApplicationTracker markAsApplied(String jobId) {
        JobTarget job = jobRepo.findById(jobId)
            .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));

        // Check if already tracked
        var existing = trackerRepo.findByJobTargetId(jobId);
        if (existing.isPresent()) {
            return existing.get();
        }

        job.setStatus("APPLIED");
        jobRepo.save(job);

        ApplicationTracker tracker = new ApplicationTracker();
        tracker.setJobTarget(job);
        tracker.setAppliedDate(LocalDateTime.now());
        tracker.setCurrentStage("APPLIED");

        return trackerRepo.save(tracker);
    }

    @Transactional
    public ApplicationTracker updateStage(String trackerId, String stage, String notes) {
        ApplicationTracker tracker = trackerRepo.findById(trackerId)
            .orElseThrow(() -> new RuntimeException("Tracker not found: " + trackerId));

        tracker.setCurrentStage(stage);
        if (notes != null) tracker.setFeedbackNotes(notes);

        // Update job status too
        JobTarget job = jobRepo.findById(tracker.getJobTargetId()).orElse(null);
        if (job != null) {
            if ("REJECTED".equals(stage)) job.setStatus("REJECTED");
            else if ("OFFER".equals(stage)) job.setStatus("OFFER");
            jobRepo.save(job);
        }

        return trackerRepo.save(tracker);
    }

    @Transactional
    public Map<String, Object> generateFeedback(String trackerId, String notes) {
        ApplicationTracker tracker = trackerRepo.findById(trackerId)
            .orElseThrow(() -> new RuntimeException("Tracker not found: " + trackerId));

        JobTarget job = jobRepo.findById(tracker.getJobTargetId()).orElse(null);
        String role = job != null ? job.getTitle() : "Unknown Role";
        String company = job != null ? job.getCompanyName() : "Unknown Company";
        String stage = tracker.getCurrentStage();

        User user = userRepo.findById("default-user").orElse(null);
        String profile = user != null && user.getProfileData() != null ? user.getProfileData() : "{}";

        Map<String, Object> feedback = aiService.generateFeedback(role, company, stage, notes, profile);

        // Save insight to tracker
        tracker.setSystemInsight((String) feedback.get("blunt_insight") + "\n\n" + feedback.get("next_steps"));
        tracker.setFeedbackNotes(notes);
        trackerRepo.save(tracker);

        return feedback;
    }

    public List<ApplicationTracker> getAllTracked() {
        return trackerRepo.findAllByOrderByUpdatedAtDesc();
    }

    public ApplicationTracker getTracker(String trackerId) {
        return trackerRepo.findById(trackerId)
            .orElseThrow(() -> new RuntimeException("Tracker not found: " + trackerId));
    }
}

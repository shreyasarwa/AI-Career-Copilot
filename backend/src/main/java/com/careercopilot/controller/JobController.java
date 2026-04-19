package com.careercopilot.controller;

import com.careercopilot.model.JobAnalysis;
import com.careercopilot.model.JobTarget;
import com.careercopilot.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    /**
     * Submit a new job for analysis.
     * Body: { "rawDescription": "...", "sourceUrl": "..." }
     */
    @PostMapping
    public ResponseEntity<JobTarget> submitJob(@RequestBody Map<String, String> body) {
        String rawDescription = body.get("rawDescription");
        String sourceUrl = body.getOrDefault("sourceUrl", null);

        if (rawDescription == null || rawDescription.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        JobTarget job = jobService.submitJob(rawDescription, sourceUrl);
        return ResponseEntity.ok(job);
    }

    /**
     * Get all submitted jobs.
     */
    @GetMapping
    public ResponseEntity<List<JobTarget>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    /**
     * Get a specific job with its analysis.
     */
    @GetMapping("/{jobId}")
    public ResponseEntity<JobTarget> getJob(@PathVariable String jobId) {
        try {
            return ResponseEntity.ok(jobService.getJob(jobId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get just the analysis for a job.
     */
    @GetMapping("/{jobId}/analysis")
    public ResponseEntity<JobAnalysis> getAnalysis(@PathVariable String jobId) {
        try {
            return ResponseEntity.ok(jobService.getAnalysis(jobId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

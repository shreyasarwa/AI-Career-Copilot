package com.careercopilot.controller;

import com.careercopilot.model.TailoredResume;
import com.careercopilot.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    /**
     * Generate a tailored resume for a specific job.
     */
    @PostMapping("/{jobId}/resume/tailor")
    public ResponseEntity<TailoredResume> tailorResume(@PathVariable String jobId) {
        try {
            TailoredResume resume = resumeService.tailorResume(jobId);
            return ResponseEntity.ok(resume);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get the tailored resume for a job.
     */
    @GetMapping("/{jobId}/resume")
    public ResponseEntity<TailoredResume> getResume(@PathVariable String jobId) {
        try {
            return ResponseEntity.ok(resumeService.getResume(jobId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

package com.careercopilot.controller;

import com.careercopilot.model.ApplicationTracker;
import com.careercopilot.service.TrackerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TrackerController {

    private final TrackerService trackerService;

    public TrackerController(TrackerService trackerService) {
        this.trackerService = trackerService;
    }

    /**
     * Mark a job as applied, creating a tracker entry.
     */
    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<ApplicationTracker> markApplied(@PathVariable String jobId) {
        try {
            return ResponseEntity.ok(trackerService.markAsApplied(jobId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all tracked applications.
     */
    @GetMapping("/tracker")
    public ResponseEntity<List<ApplicationTracker>> getAllTracked() {
        return ResponseEntity.ok(trackerService.getAllTracked());
    }

    /**
     * Update the stage of an application.
     * Body: { "stage": "INTERVIEWING", "notes": "Had phone screen" }
     */
    @PutMapping("/tracker/{trackerId}")
    public ResponseEntity<ApplicationTracker> updateStage(
            @PathVariable String trackerId,
            @RequestBody Map<String, String> body) {
        try {
            String stage = body.get("stage");
            String notes = body.getOrDefault("notes", null);
            return ResponseEntity.ok(trackerService.updateStage(trackerId, stage, notes));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Generate AI feedback for a tracked application.
     * Body: { "notes": "No specific feedback given." }
     */
    @PostMapping("/tracker/{trackerId}/feedback")
    public ResponseEntity<Map<String, Object>> generateFeedback(
            @PathVariable String trackerId,
            @RequestBody Map<String, String> body) {
        try {
            String notes = body.getOrDefault("notes", "No specific feedback provided.");
            return ResponseEntity.ok(trackerService.generateFeedback(trackerId, notes));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

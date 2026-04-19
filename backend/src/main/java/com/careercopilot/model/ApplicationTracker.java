package com.careercopilot.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "application_trackers")
public class ApplicationTracker {

    @Id
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_target_id")
    @JsonIgnore
    private JobTarget jobTarget;

    @Column(name = "job_target_id", insertable = false, updatable = false)
    private String jobTargetId;

    private LocalDateTime appliedDate;

    private String currentStage; // SAVED, APPLIED, INTERVIEWING, REJECTED, OFFER

    @Column(columnDefinition = "TEXT")
    private String feedbackNotes;

    @Column(columnDefinition = "TEXT")
    private String systemInsight; // AI-generated analysis

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (currentStage == null) currentStage = "APPLIED";
        if (appliedDate == null) appliedDate = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public ApplicationTracker() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public JobTarget getJobTarget() { return jobTarget; }
    public void setJobTarget(JobTarget jobTarget) { this.jobTarget = jobTarget; }

    public String getJobTargetId() { return jobTargetId; }

    public LocalDateTime getAppliedDate() { return appliedDate; }
    public void setAppliedDate(LocalDateTime appliedDate) { this.appliedDate = appliedDate; }

    public String getCurrentStage() { return currentStage; }
    public void setCurrentStage(String currentStage) { this.currentStage = currentStage; }

    public String getFeedbackNotes() { return feedbackNotes; }
    public void setFeedbackNotes(String feedbackNotes) { this.feedbackNotes = feedbackNotes; }

    public String getSystemInsight() { return systemInsight; }
    public void setSystemInsight(String systemInsight) { this.systemInsight = systemInsight; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

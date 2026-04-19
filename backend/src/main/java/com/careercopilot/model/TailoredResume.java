package com.careercopilot.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tailored_resumes")
public class TailoredResume {

    @Id
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_target_id")
    @JsonIgnore
    private JobTarget jobTarget;

    @Column(columnDefinition = "TEXT")
    private String content; // Markdown resume

    @Column(columnDefinition = "TEXT")
    private String highlights; // JSON: what was changed and why

    private Boolean isAtsOptimized;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (isAtsOptimized == null) isAtsOptimized = true;
    }

    public TailoredResume() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public JobTarget getJobTarget() { return jobTarget; }
    public void setJobTarget(JobTarget jobTarget) { this.jobTarget = jobTarget; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getHighlights() { return highlights; }
    public void setHighlights(String highlights) { this.highlights = highlights; }

    public Boolean getIsAtsOptimized() { return isAtsOptimized; }
    public void setIsAtsOptimized(Boolean isAtsOptimized) { this.isAtsOptimized = isAtsOptimized; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

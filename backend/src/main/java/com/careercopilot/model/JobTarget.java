package com.careercopilot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job_targets")
public class JobTarget {

    @Id
    private String id;

    @Column(name = "user_id")
    private String userId;

    private String title;
    private String companyName;
    private String sourceUrl;

    @Column(columnDefinition = "TEXT")
    private String rawDescription;

    private String status; // ANALYZING, EVALUATED, APPLIED, REJECTED, OFFER

    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "jobTarget", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private JobAnalysis analysis;

    @OneToOne(mappedBy = "jobTarget", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private TailoredResume tailoredResume;

    @OneToOne(mappedBy = "jobTarget", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ApplicationTracker tracker;

    @PrePersist
    public void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = "ANALYZING";
        if (userId == null) userId = "default-user";
    }

    public JobTarget() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getRawDescription() { return rawDescription; }
    public void setRawDescription(String rawDescription) { this.rawDescription = rawDescription; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public JobAnalysis getAnalysis() { return analysis; }
    public void setAnalysis(JobAnalysis analysis) { this.analysis = analysis; }

    public TailoredResume getTailoredResume() { return tailoredResume; }
    public void setTailoredResume(TailoredResume tailoredResume) { this.tailoredResume = tailoredResume; }

    public ApplicationTracker getTracker() { return tracker; }
    public void setTracker(ApplicationTracker tracker) { this.tracker = tracker; }
}

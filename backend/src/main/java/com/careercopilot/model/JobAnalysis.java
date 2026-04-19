package com.careercopilot.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "job_analyses")
public class JobAnalysis {

    @Id
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_target_id")
    @JsonIgnore
    private JobTarget jobTarget;

    @Column(columnDefinition = "TEXT")
    private String intentSummary;

    @Column(columnDefinition = "TEXT")
    private String requiredSkills; // JSON array

    @Column(columnDefinition = "TEXT")
    private String optionalSkills; // JSON array

    @Column(columnDefinition = "TEXT")
    private String hiddenExpectations;

    private Integer matchScore;

    @Column(columnDefinition = "TEXT")
    private String matchReasoning;

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "jobAnalysis", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<SkillGap> skillGaps = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public JobAnalysis() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public JobTarget getJobTarget() { return jobTarget; }
    public void setJobTarget(JobTarget jobTarget) { this.jobTarget = jobTarget; }

    public String getIntentSummary() { return intentSummary; }
    public void setIntentSummary(String intentSummary) { this.intentSummary = intentSummary; }

    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }

    public String getOptionalSkills() { return optionalSkills; }
    public void setOptionalSkills(String optionalSkills) { this.optionalSkills = optionalSkills; }

    public String getHiddenExpectations() { return hiddenExpectations; }
    public void setHiddenExpectations(String hiddenExpectations) { this.hiddenExpectations = hiddenExpectations; }

    public Integer getMatchScore() { return matchScore; }
    public void setMatchScore(Integer matchScore) { this.matchScore = matchScore; }

    public String getMatchReasoning() { return matchReasoning; }
    public void setMatchReasoning(String matchReasoning) { this.matchReasoning = matchReasoning; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<SkillGap> getSkillGaps() { return skillGaps; }
    public void setSkillGaps(List<SkillGap> skillGaps) { this.skillGaps = skillGaps; }
}

package com.careercopilot.repository;

import com.careercopilot.model.JobAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JobAnalysisRepository extends JpaRepository<JobAnalysis, String> {
    Optional<JobAnalysis> findByJobTargetId(String jobTargetId);
}

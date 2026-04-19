package com.careercopilot.repository;

import com.careercopilot.model.TailoredResume;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TailoredResumeRepository extends JpaRepository<TailoredResume, String> {
    Optional<TailoredResume> findByJobTargetId(String jobTargetId);
}

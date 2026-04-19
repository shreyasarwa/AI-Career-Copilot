package com.careercopilot.repository;

import com.careercopilot.model.JobTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobTargetRepository extends JpaRepository<JobTarget, String> {
    List<JobTarget> findByUserIdOrderByCreatedAtDesc(String userId);
    List<JobTarget> findByStatusOrderByCreatedAtDesc(String status);
}

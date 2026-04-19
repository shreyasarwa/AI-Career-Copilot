package com.careercopilot.repository;

import com.careercopilot.model.ApplicationTracker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationTrackerRepository extends JpaRepository<ApplicationTracker, String> {
    Optional<ApplicationTracker> findByJobTargetId(String jobTargetId);
    List<ApplicationTracker> findAllByOrderByUpdatedAtDesc();
}

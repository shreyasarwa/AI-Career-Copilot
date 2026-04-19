package com.careercopilot.controller;

import com.careercopilot.model.User;
import com.careercopilot.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository userRepo;

    public UserController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    /**
     * Get user profile.
     */
    @GetMapping
    public ResponseEntity<User> getProfile() {
        User user = userRepo.findById("default-user").orElse(null);
        if (user == null) {
            // Create default user on first access
            user = new User();
            user.setId("default-user");
            user.setFullName("Job Seeker");
            user.setEmail("user@careercopilot.local");
            user.setProfileData("""
                {
                  "title": "Software Engineer",
                  "experience_years": 4,
                  "skills": ["Java", "Spring Boot", "React", "SQL", "Git", "REST APIs", "Docker"],
                  "education": "B.S. Computer Science",
                  "summary": "Full-stack engineer with 4 years building web applications and backend services."
                }
                """);
            user = userRepo.save(user);
        }
        return ResponseEntity.ok(user);
    }

    /**
     * Update user profile.
     * Body: { "fullName": "...", "email": "...", "profileData": "..." }
     */
    @PutMapping
    public ResponseEntity<User> updateProfile(@RequestBody Map<String, String> body) {
        User user = userRepo.findById("default-user").orElse(new User());
        user.setId("default-user");

        if (body.containsKey("fullName")) user.setFullName(body.get("fullName"));
        if (body.containsKey("email")) user.setEmail(body.get("email"));
        if (body.containsKey("profileData")) user.setProfileData(body.get("profileData"));

        return ResponseEntity.ok(userRepo.save(user));
    }
}

package com.example.hostel.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.hostel.model.Application;
import com.example.hostel.model.EApplicationStatus;
import com.example.hostel.repository.ApplicationRepository;
import com.example.hostel.payload.request.ApplicationStatusRequest;
import com.example.hostel.payload.response.MessageResponse;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/apply") // Base path for all application-related endpoints
public class ApplicationController {

    @Autowired
    ApplicationRepository applicationRepository;

    // === PUBLIC ENDPOINTS ===

    /**
     * [PUBLIC] Submit a new hostel application
     */
    @PostMapping
    public ResponseEntity<?> submitApplication(@Valid @RequestBody Application applicationRequest) {
        if (applicationRepository.existsByEmail(applicationRequest.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: An application with this email already exists."));
        }

        Application application = new Application();
        application.setName(applicationRequest.getName());
        application.setEmail(applicationRequest.getEmail());
        application.setPhone(applicationRequest.getPhone());
        application.setPreferredRoomType(applicationRequest.getPreferredRoomType());
        application.setStatus(EApplicationStatus.PENDING); // Default status

        applicationRepository.save(application);
        return ResponseEntity.ok(new MessageResponse("Application submitted successfully!"));
    }

    /**
     * [PUBLIC] Check application status by email
     */
    @GetMapping("/status")
    public ResponseEntity<?> getApplicationStatus(@RequestParam String email) {
        Optional<Application> application = applicationRepository.findByEmail(email);

        if (!application.isPresent()) {
            return ResponseEntity.status(404)
                    .body(new MessageResponse("Error: No application found with this email."));
        }

        // Return the whole application object (or just the status)
        return ResponseEntity.ok(application.get());
    }

    // === ADMIN ENDPOINTS ===

    /**
     * [ADMIN] Get all applications
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Application> getAllApplications() {
        return applicationRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * [ADMIN] Update the status of an application
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Application> updateApplicationStatus(@PathVariable Long id,
            @Valid @RequestBody ApplicationStatusRequest statusRequest) {
        
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Application not found."));

        application.setStatus(statusRequest.getStatus());
        
        final Application updatedApplication = applicationRepository.save(application);
        return ResponseEntity.ok(updatedApplication);
    }
}
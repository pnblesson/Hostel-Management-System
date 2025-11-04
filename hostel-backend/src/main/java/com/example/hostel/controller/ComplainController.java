package com.example.hostel.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.hostel.model.Complain;
import com.example.hostel.model.EComplainStatus;
import com.example.hostel.repository.ComplainRepository;
import com.example.hostel.payload.request.UpdateStatusRequest;
import com.example.hostel.security.services.UserDetailsImpl;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/complains")
public class ComplainController {

    @Autowired
    ComplainRepository complainRepository;

    // === STUDENT ENDPOINTS ===

    /**
     * [STUDENT] Create a new complain
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> createComplain(@Valid @RequestBody Complain complainRequest) {
        // Get the currently logged-in user's username
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String username = userDetails.getUsername();

        // Create new complain object
        Complain complain = new Complain();
        complain.setUsername(username);
        complain.setRoomNumber(complainRequest.getRoomNumber());
        complain.setIssueType(complainRequest.getIssueType());
        complain.setDescription(complainRequest.getDescription());
        complain.setStatus(EComplainStatus.PENDING); // Set default status

        complainRepository.save(complain);
        return ResponseEntity.ok(complain);
    }

    /**
     * [STUDENT] Get all complains for the currently logged-in student
     */
    @GetMapping("/my-complains")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Complain> getMyComplains() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String username = userDetails.getUsername();

        return complainRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    // === ADMIN ENDPOINTS ===

    /**
     * [ADMIN] Get all complains from all students
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Complain> getAllComplains() {
        return complainRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * [ADMIN] Update the status of a complain
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Complain> updateComplainStatus(@PathVariable Long id, 
                                                         @Valid @RequestBody UpdateStatusRequest statusRequest) {
        Complain complain = complainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Complain not found."));
        
        complain.setStatus(statusRequest.getStatus());
        
        final Complain updatedComplain = complainRepository.save(complain);
        return ResponseEntity.ok(updatedComplain);
    }
}
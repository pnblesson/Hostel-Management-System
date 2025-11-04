package com.example.hostel.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hostel.model.Notice;
import com.example.hostel.payload.response.MessageResponse;
import com.example.hostel.repository.NoticeRepository;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    
    @Autowired
    NoticeRepository noticeRepository;

    // === STUDENT & ADMIN ENDPOINT ===

    /**
     * [STUDENT & ADMIN] Get all notices, newest first
     */
    @GetMapping
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public List<Notice> getAllNotices() {
        // Use the custom repository method to get notices sorted
        return noticeRepository.findAllByOrderByCreatedAtDesc();
    }

    // === ADMIN ENDPOINTS ===

    /**
     * [ADMIN] Create a new notice
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createNotice(@Valid @RequestBody Notice notice) {
        Notice newNotice = new Notice(null, notice.getTitle(), notice.getContent(), null);
        noticeRepository.save(newNotice);
        return ResponseEntity.ok(new MessageResponse("Notice created successfully!"));
    }

    /**
     * [ADMIN] Update an existing notice
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateNotice(@PathVariable Long id, @Valid @RequestBody Notice noticeDetails) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Notice not found."));

        notice.setTitle(noticeDetails.getTitle());
        notice.setContent(noticeDetails.getContent());
        
        noticeRepository.save(notice);
        return ResponseEntity.ok(new MessageResponse("Notice updated successfully!"));
    }

    /**
     * [ADMIN] Delete a notice
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteNotice(@PathVariable Long id) {
        if (!noticeRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Notice not found."));
        }

        noticeRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Notice deleted successfully!"));
    }
}
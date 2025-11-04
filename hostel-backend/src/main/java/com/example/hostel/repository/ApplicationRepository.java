package com.example.hostel.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.hostel.model.Application;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // Find all applications for the admin, newest first
    List<Application> findAllByOrderByCreatedAtDesc();

    // Find a single application by email to check status
    Optional<Application> findByEmail(String email);

    // Check if an application with this email already exists
    Boolean existsByEmail(String email);
}
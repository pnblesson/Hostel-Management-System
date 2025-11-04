package com.example.hostel.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.hostel.model.Complain;

@Repository
public interface ComplainRepository extends JpaRepository<Complain, Long> {

    // Find all complains for a specific student, newest first
    List<Complain> findByUsernameOrderByCreatedAtDesc(String username);

    // Find all complains for the admin, newest first
    List<Complain> findAllByOrderByCreatedAtDesc();
}
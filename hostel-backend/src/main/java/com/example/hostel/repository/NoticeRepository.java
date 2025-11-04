package com.example.hostel.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.hostel.model.Notice;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, Long> {

    // Custom query to get all notices, ordered by creation date (newest first)
    List<Notice> findAllByOrderByCreatedAtDesc();
}
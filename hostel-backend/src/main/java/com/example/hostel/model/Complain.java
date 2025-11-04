package com.example.hostel.model;

import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "complains")
@Getter
@Setter
@NoArgsConstructor
public class Complain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // We'll store the username of the student who filed the complain
    @NotBlank
    @Column(length = 100)
    private String username;

    @NotBlank
    @Column(length = 20)
    private String roomNumber;

    @NotBlank
    @Column(length = 50)
    private String issueType; // e.g., "Electricity", "Plumbing", "Internet"

    @NotBlank
    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EComplainStatus status;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
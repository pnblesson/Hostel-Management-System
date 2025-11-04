package com.example.hostel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String roomNumber;

    @NotBlank
    private String type; // e.g., "Single", "Double", "Triple"

    @PositiveOrZero
    private int occupancy; // Max number of people

    private boolean isAvailable = true;

    public Room(String roomNumber, String type, int occupancy) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.occupancy = occupancy;
        this.isAvailable = true;
    }
}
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

import com.example.hostel.model.Room;
import com.example.hostel.payload.response.MessageResponse;
import com.example.hostel.repository.RoomRepository;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    RoomRepository roomRepository;

    // === ADMIN ENDPOINTS ===
    // These endpoints require the user to have 'ROLE_ADMIN'
    
    /**
     * [ADMIN] Get all rooms (available or not)
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    /**
     * [ADMIN] Create a new room
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createRoom(@Valid @RequestBody Room room) {
        if (roomRepository.existsByRoomNumber(room.getRoomNumber())) {
             return ResponseEntity.badRequest().body(new MessageResponse("Error: Room number is already in use!"));
        }
        
        Room newRoom = new Room(); 
        newRoom.setRoomNumber(room.getRoomNumber());
        newRoom.setType(room.getType());
        newRoom.setOccupancy(0); // Always set occupancy to 0 for a new room
        newRoom.setAvailable(true);
        
        roomRepository.save(newRoom);
        
        return ResponseEntity.ok(new MessageResponse("Room created successfully!"));
    }

    /**
     * [ADMIN] Update an existing room
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRoom(@PathVariable Long id, @Valid @RequestBody Room roomDetails) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Room not found."));

        // Check if room number is being changed and if the new one is already taken
        if (!room.getRoomNumber().equals(roomDetails.getRoomNumber()) &&
            roomRepository.existsByRoomNumber(roomDetails.getRoomNumber())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Room number is already in use!"));
        }

        room.setRoomNumber(roomDetails.getRoomNumber());
        room.setType(roomDetails.getType());
        room.setOccupancy(roomDetails.getOccupancy());
        room.setAvailable(roomDetails.isAvailable());

        roomRepository.save(room);
        
        return ResponseEntity.ok(new MessageResponse("Room updated successfully!"));
    }

    /**
     * [ADMIN] Delete a room
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRoom(@PathVariable Long id) {
        if (!roomRepository.existsById(id)) {
             return ResponseEntity.badRequest().body(new MessageResponse("Error: Room not found."));
        }
        
        roomRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Room deleted successfully!"));
    }

    // === STUDENT ENDPOINT ===
    
    /**
     * [STUDENT & ADMIN] Get all *available* rooms
     */
    @GetMapping("/available")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public List<Room> getAvailableRooms() {
        return roomRepository.findByIsAvailable(true);
    }
}
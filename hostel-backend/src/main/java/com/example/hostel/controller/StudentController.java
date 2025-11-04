package com.example.hostel.controller;

import com.example.hostel.model.User;
import com.example.hostel.model.Room;
import com.example.hostel.repository.UserRepository;
import com.example.hostel.repository.RoomRepository;
import com.example.hostel.payload.response.MessageResponse;
import com.example.hostel.payload.request.AssignRoomRequest;
import com.example.hostel.security.services.UserDetailsImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoomRepository roomRepository;

    /**
     * [STUDENT & ADMIN] Get the currently logged-in user's details
     * This is needed for the student "My Status" page.
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<User> getMyDetails(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Error: User not found."));
        return ResponseEntity.ok(user);
    }

    /**
     * [ADMIN] Get all users (students and admins)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        // This gets ALL users. The frontend will filter for students.
        return userRepository.findAll();
    }

    /**
     * [ADMIN] Delete a student by their ID
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: User not found."));
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("User deleted successfully!"));
    }

    /**
     * [ADMIN] Assign a room to a student
     */
    @PostMapping("/assign-room")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignRoom(@RequestBody AssignRoomRequest assignRequest) {
        
        User user = userRepository.findById(assignRequest.getStudentId())
                .orElseThrow(() -> new RuntimeException("Error: User not found."));
        
        Room room = roomRepository.findById(assignRequest.getRoomId())
                .orElseThrow(() -> new RuntimeException("Error: Room not found."));

        if (room.getOccupancy() >= 4) { // Assuming capacity is 4
             return ResponseEntity.badRequest().body(new MessageResponse("Error: Room is already full."));
        }

        // Assign user to room
        user.setRoomId(room.getId());
        userRepository.save(user);

        // Increment room occupancy
        room.setOccupancy(room.getOccupancy() + 1);
        roomRepository.save(room);

        return ResponseEntity.ok(new MessageResponse("Room assigned successfully."));
    }

    /**
     * [ADMIN] Unassign a room from a student
     */
    @PostMapping("/unassign-room")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> unassignRoom(@RequestBody AssignRoomRequest assignRequest) {
        
        // Use getStudentId() from the request body
        User user = userRepository.findById(assignRequest.getStudentId())
                .orElseThrow(() -> new RuntimeException("Error: User not found."));
        
        Long roomId = user.getRoomId();

        if (roomId != null) {
            Room room = roomRepository.findById(roomId)
                    .orElse(null); // Find the room they were in
            
            if (room != null) {
                // Decrement occupancy
                room.setOccupancy(Math.max(0, room.getOccupancy() - 1)); // Prevent negative
                roomRepository.save(room);
            }
        }

        // Remove room from user
        user.setRoomId(null);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("Room unassigned successfully."));
    }
}
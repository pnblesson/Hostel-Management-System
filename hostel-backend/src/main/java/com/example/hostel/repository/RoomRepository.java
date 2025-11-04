package com.example.hostel.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.hostel.model.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    // Find all rooms where isAvailable is true
    List<Room> findByIsAvailable(boolean isAvailable);

	boolean existsByRoomNumber(String roomNumber);
}
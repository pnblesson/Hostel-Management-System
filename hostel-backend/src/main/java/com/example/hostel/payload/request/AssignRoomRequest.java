package com.example.hostel.payload.request;

// This is a simple DTO to pass IDs for room assignment
public class AssignRoomRequest {
    private Long studentId;
    private Long roomId;

    // Getters
    public Long getStudentId() {
        return studentId;
    }
    public Long getRoomId() {
        return roomId;
    }

    // Setters
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }
}

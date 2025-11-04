// This is a new DTO. Create a 'request' package in 'payload' if it doesn't exist
package com.example.hostel.payload.request;

import com.example.hostel.model.EComplainStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateStatusRequest {
    
    @NotNull
    private EComplainStatus status;
}
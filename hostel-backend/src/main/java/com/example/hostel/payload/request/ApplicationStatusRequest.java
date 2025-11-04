// Create this new file in src/main/java/com/example/hostel/payload/request/
package com.example.hostel.payload.request;

import com.example.hostel.model.EApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationStatusRequest {
    
    @NotNull
    private EApplicationStatus status;
}
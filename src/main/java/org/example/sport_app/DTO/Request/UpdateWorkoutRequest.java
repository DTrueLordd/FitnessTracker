package org.example.sport_app.DTO.Request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateWorkoutRequest {
    @Size(max = 500, message = "Note must be at most 500 characters")
    private String note;
    private LocalDate date;
}

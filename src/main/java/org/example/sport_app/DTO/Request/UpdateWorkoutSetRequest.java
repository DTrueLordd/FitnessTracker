package org.example.sport_app.DTO.Request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateWorkoutSetRequest {
    @Positive(message = "Reps must be positive")
    private Integer reps;

    @PositiveOrZero(message = "Weight must be zero or positive")
    private Float weight;

    @Size(max = 500, message = "Note must be at most 500 characters")
    private String note;
}

package org.example.sport_app.DTO.Request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class WorkoutExerciseRequest {
    @NotNull(message = "exerciseId is required")
    private UUID exerciseId;
}

package org.example.sport_app.DTO.Request;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class WorkoutExerciseRequest {
    private UUID exerciseId;
}

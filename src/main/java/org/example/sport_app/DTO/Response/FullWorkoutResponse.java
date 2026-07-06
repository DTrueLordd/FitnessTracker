package org.example.sport_app.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.sport_app.Entity.WorkoutSet;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class FullWorkoutResponse {
    private WorkoutDto workoutDto;
    private List<WorkoutExerciseDto> workoutExercisesDto;

}

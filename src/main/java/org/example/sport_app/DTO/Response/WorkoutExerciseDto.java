package org.example.sport_app.DTO.Response;

import lombok.Data;
import org.example.sport_app.Enum.Muscle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
public class WorkoutExerciseDto {
    private UUID id;
    private UUID exerciseId;
    private String exerciseName;
    private Set<Muscle> muscles = new HashSet<>();
    private List<WorkoutSetDto> sets = new ArrayList<>();
}

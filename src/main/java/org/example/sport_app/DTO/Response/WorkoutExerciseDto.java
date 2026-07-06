package org.example.sport_app.DTO.Response;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class WorkoutExerciseDto {
    private UUID id;
    private UUID exerciseId;
    private List<WorkoutSetDto> sets = new ArrayList<>();
 }

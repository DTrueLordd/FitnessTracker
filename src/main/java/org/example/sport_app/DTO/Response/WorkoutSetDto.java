package org.example.sport_app.DTO.Response;

import lombok.Data;

import java.util.UUID;

@Data
public class WorkoutSetDto {
    private UUID id;
    private Integer reps;
    private Float weight = 0f;
    private String note;
    private Integer orderIndex;
}

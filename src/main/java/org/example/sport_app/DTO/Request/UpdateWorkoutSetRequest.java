package org.example.sport_app.DTO.Request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateWorkoutSetRequest {
    private Integer reps;
    private Float weight = 0f;
    private String note;
}

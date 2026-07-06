package org.example.sport_app.DTO.Request;

import lombok.*;
import org.example.sport_app.DTO.Response.WorkoutSetDto;

import java.util.UUID;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutSetRequest {
    private Integer reps;
    private Float weight;
    private String note;


}

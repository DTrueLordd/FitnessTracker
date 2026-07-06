package org.example.sport_app.DTO.Response;

import lombok.Data;
import org.example.sport_app.Enum.Muscle;

import java.util.*;

@Data
public class ExerciseDto {
    private UUID id;
    private String name;
    private String description;
    private Set<Muscle> muscles = new HashSet<>();
}

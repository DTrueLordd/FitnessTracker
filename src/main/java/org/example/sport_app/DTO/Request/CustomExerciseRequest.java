package org.example.sport_app.DTO.Request;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.example.sport_app.Enum.Muscle;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class CustomExerciseRequest {
    private String name;
    private Set<Muscle> muscles = new HashSet<>();
}

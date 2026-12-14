package org.example.sport_app.DTO.Request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.example.sport_app.Enum.Muscle;

import java.util.Set;

@Getter
@Setter
public class UpdateCustomExerciseRequest {
    @Size(min = 1, max = 120, message = "Exercise name must be between 1 and 120 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    private Set<Muscle> muscles;
}

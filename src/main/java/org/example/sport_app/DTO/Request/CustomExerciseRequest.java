package org.example.sport_app.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.example.sport_app.Enum.Muscle;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class CustomExerciseRequest {
    @NotBlank(message = "Exercise name is required")
    @Size(max = 120, message = "Exercise name must be at most 120 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @NotEmpty(message = "At least one muscle group is required")
    private Set<Muscle> muscles = new HashSet<>();
}

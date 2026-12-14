package org.example.sport_app.DTO.Request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutSetRequest {
    @NotNull(message = "Reps are required")
    @Positive(message = "Reps must be positive")
    private Integer reps;

    @PositiveOrZero(message = "Weight must be zero or positive")
    private Float weight;

    @Size(max = 500, message = "Note must be at most 500 characters")
    private String note;
}

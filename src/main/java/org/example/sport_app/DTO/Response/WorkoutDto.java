package org.example.sport_app.DTO.Response;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data

public class WorkoutDto {
    private UUID id;
    private LocalDate date;
    private String note;
}

package org.example.sport_app.DTO.Request;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class WorkoutRequest {
   private String note;
   private LocalDate date;
}

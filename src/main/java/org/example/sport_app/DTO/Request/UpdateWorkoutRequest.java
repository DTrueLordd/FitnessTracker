package org.example.sport_app.DTO.Request;



import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateWorkoutRequest {

    private String note;
    private LocalDate date;

}

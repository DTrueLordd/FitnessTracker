package org.example.sport_app.Mapper;

import org.example.sport_app.DTO.Response.WorkoutSetDto;
import org.example.sport_app.Entity.WorkoutSet;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WorkoutSetMapper {
    public WorkoutSetDto toDto(WorkoutSet workoutSet);
    public WorkoutSet toSet(WorkoutSetDto dto);
}

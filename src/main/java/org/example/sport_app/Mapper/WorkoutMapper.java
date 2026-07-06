package org.example.sport_app.Mapper;

import org.example.sport_app.DTO.Response.ExerciseDto;
import org.example.sport_app.DTO.Response.WorkoutDto;
import org.example.sport_app.Entity.Exercise;
import org.example.sport_app.Entity.Workout;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WorkoutMapper {
    WorkoutDto toDto(Workout workout);
    List<WorkoutDto> toDtos(List<Workout> workouts);

}

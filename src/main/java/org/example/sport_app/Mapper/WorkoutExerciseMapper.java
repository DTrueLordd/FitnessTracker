package org.example.sport_app.Mapper;

import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.Entity.WorkoutExercise;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WorkoutExerciseMapper {
    @Mapping(target = "exerciseId", source = "exercise.id")
//    @Mapping(target = "workoutId", source = "workout.id")
    public WorkoutExerciseDto toDto(WorkoutExercise workoutExercise);

    List<WorkoutExerciseDto> toDtos(List<WorkoutExercise> workoutExercises);
}

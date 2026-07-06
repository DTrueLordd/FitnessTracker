package org.example.sport_app.Mapper;

import org.example.sport_app.DTO.Response.ExerciseDto;
import org.example.sport_app.Entity.Exercise;
import org.mapstruct.Mapper;

import java.util.List;


@Mapper(componentModel = "spring")
public interface ExerciseMapper {


    ExerciseDto toDto(Exercise exercise);
    Exercise toExercise(ExerciseDto dto);
    List<ExerciseDto> toDtos(List<Exercise> exercises);

}

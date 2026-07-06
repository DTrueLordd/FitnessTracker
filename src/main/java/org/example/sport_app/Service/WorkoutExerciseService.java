package org.example.sport_app.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.WorkoutExerciseRequest;
import org.example.sport_app.DTO.Request.WorkoutSetRequest;
import org.example.sport_app.DTO.Response.WorkoutDto;
import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.DTO.Response.WorkoutSetDto;
import org.example.sport_app.Entity.Exercise;
import org.example.sport_app.Entity.WorkoutExercise;
import org.example.sport_app.Entity.WorkoutSet;
import org.example.sport_app.Exception.ResourceNotFoundException;
import org.example.sport_app.Mapper.WorkoutExerciseMapper;
import org.example.sport_app.Mapper.WorkoutSetMapper;
import org.example.sport_app.Repository.WorkoutExerciseRepository;
import org.example.sport_app.Repository.WorkoutRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class WorkoutExerciseService {
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final WorkoutSetService workoutSetService;
    private final WorkoutExerciseMapper workoutExerciseMapper;
    private final ExerciseService exerciseRepository;
    private final WorkoutRepository workoutRepository;
    private final ExerciseService exerciseService;


// Устранить проблемы с безопасностью связанные с проверкой на наличие прав.
    // Переписать контроллеры и переделать их под вложенные


    //path variable?
    @Transactional
    @PreAuthorize("@workoutSecurity.isWorkoutOwner()sWorkoutOwner(#workout_id, authentication.principal.id)")
    public WorkoutExerciseDto addExerciseToWorkout(UUID workout_id, WorkoutExerciseRequest request) {
        WorkoutExercise workoutExercise = new WorkoutExercise();

        Exercise exercise = exerciseService.findByIdOrThrow(request.getExerciseId());
        workoutExercise.setWorkout(workoutRepository.findById(workout_id).orElseThrow(() -> new ResourceNotFoundException("Workout not found")));
        return workoutExerciseMapper.toDto(workoutExerciseRepository.save(workoutExercise));
    }

    @PreAuthorize("@workoutSecurity.isWorkoutOwner()orkoutOwner(#workout_id, authentication.principal.id)")
    public List<WorkoutExerciseDto> getWorkoutExercises(UUID workout_id) {
        return workoutExerciseMapper.toDtos(workoutExerciseRepository.findAllByWorkoutId(workout_id));

    }


    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public Page<WorkoutExerciseDto> getWorkoutExercises(UUID workout_id, int page, int size) {
        return workoutExerciseRepository.findAllByWorkoutId(workout_id, PageRequest.of(page, size)).map(workoutExerciseMapper::toDto);

    }

    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public WorkoutExerciseDto getWorkoutExercise(UUID workout_id, UUID workout_ex_id) {

        return workoutExerciseMapper.toDto(
                workoutExerciseRepository.findById(workout_ex_id).orElseThrow(() -> new ResourceNotFoundException("Workout Exercise not found")));
    }

}

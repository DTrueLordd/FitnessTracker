package org.example.sport_app.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.WorkoutExerciseRequest;
import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.Entity.Exercise;
import org.example.sport_app.Entity.Workout;
import org.example.sport_app.Entity.WorkoutExercise;
import org.example.sport_app.Exception.ResourceNotFoundException;
import org.example.sport_app.Mapper.WorkoutExerciseMapper;
import org.example.sport_app.Repository.WorkoutExerciseRepository;
import org.example.sport_app.Repository.WorkoutRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class WorkoutExerciseService {
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final WorkoutExerciseMapper workoutExerciseMapper;
    private final WorkoutRepository workoutRepository;
    private final ExerciseService exerciseService;

    @Transactional
    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public WorkoutExerciseDto addExerciseToWorkout(UUID workout_id, WorkoutExerciseRequest request) {
        Workout workout = workoutRepository.findById(workout_id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found"));
        Exercise exercise = exerciseService.findByIdOrThrow(request.getExerciseId());

        if (exercise.getUser() != null && !exercise.getUser().getId().equals(workout.getUser().getId())) {
            throw new AccessDeniedException("Cannot use another user's custom exercise");
        }

        WorkoutExercise workoutExercise = new WorkoutExercise();
        workoutExercise.setWorkout(workout);
        workoutExercise.setExercise(exercise);
        workoutExercise.setSets(new ArrayList<>());

        return workoutExerciseMapper.toDto(workoutExerciseRepository.save(workoutExercise));
    }

    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public List<WorkoutExerciseDto> getWorkoutExercises(UUID workout_id) {
        return workoutExerciseMapper.toDtos(workoutExerciseRepository.findAllByWorkoutId(workout_id));
    }

    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public Page<WorkoutExerciseDto> getWorkoutExercises(UUID workout_id, int page, int size) {
        return workoutExerciseRepository.findAllByWorkoutId(workout_id, PageRequest.of(page, size))
                .map(workoutExerciseMapper::toDto);
    }

    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public WorkoutExerciseDto getWorkoutExercise(UUID workout_id, UUID workout_ex_id) {
        WorkoutExercise workoutExercise = workoutExerciseRepository.findByIdAndWorkoutId(workout_ex_id, workout_id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout Exercise not found"));
        return workoutExerciseMapper.toDto(workoutExercise);
    }

    @Transactional
    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public void deleteWorkoutExercise(UUID workout_id, UUID workout_ex_id) {
        WorkoutExercise workoutExercise = workoutExerciseRepository.findByIdAndWorkoutId(workout_ex_id, workout_id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout Exercise not found"));
        workoutExerciseRepository.delete(workoutExercise);
    }
}

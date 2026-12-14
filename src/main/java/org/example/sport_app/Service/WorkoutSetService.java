package org.example.sport_app.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.UpdateWorkoutSetRequest;
import org.example.sport_app.DTO.Request.WorkoutSetRequest;
import org.example.sport_app.DTO.Response.WorkoutSetDto;
import org.example.sport_app.Entity.WorkoutExercise;
import org.example.sport_app.Entity.WorkoutSet;
import org.example.sport_app.Exception.ResourceNotFoundException;
import org.example.sport_app.Mapper.WorkoutSetMapper;
import org.example.sport_app.Repository.WorkoutExerciseRepository;
import org.example.sport_app.Repository.WorkoutSetRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class WorkoutSetService {
    private final WorkoutSetRepository workoutSetRepository;
    private final WorkoutSetMapper workoutSetMapper;
    private final WorkoutExerciseRepository workoutExerciseRepository;

    private WorkoutSet createWorkoutSet(WorkoutSetRequest request) {
        WorkoutSet set = new WorkoutSet();
        set.setReps(request.getReps());
        set.setWeight(request.getWeight() != null ? request.getWeight() : 0f);
        set.setNote(request.getNote());
        return workoutSetRepository.save(set);
    }

    @Transactional
    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workout_id, authentication.principal.id)")
    public WorkoutSetDto addNewSetToWorkoutExercise(UUID workout_id, UUID workout_ex_id, WorkoutSetRequest workoutSetRequest) {
        WorkoutExercise workoutExercise = workoutExerciseRepository
                .findByIdAndWorkoutId(workout_ex_id, workout_id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout Exercise not found"));

        WorkoutSet workoutSet = createWorkoutSet(workoutSetRequest);
        workoutExercise.addSet(workoutSet);
        workoutExerciseRepository.save(workoutExercise);

        return workoutSetMapper.toDto(workoutSet);
    }

    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workoutId, authentication.principal.id)")
    public WorkoutSetDto findById(UUID workoutId, UUID workout_ex_id, UUID w_setId) {
        WorkoutSet workoutSet = workoutSetRepository
                .findByIdAndWorkoutExerciseIdAndWorkoutExerciseWorkoutId(w_setId, workout_ex_id, workoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Set not found"));
        return workoutSetMapper.toDto(workoutSet);
    }

    @Transactional
    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workoutId, authentication.principal.id)")
    public WorkoutSetDto updateSet(UUID workoutId, UUID workout_ex_id, UUID w_setId, UpdateWorkoutSetRequest request) {
        WorkoutSet workoutSet = workoutSetRepository
                .findByIdAndWorkoutExerciseIdAndWorkoutExerciseWorkoutId(w_setId, workout_ex_id, workoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Set not found"));

        if (request.getNote() != null) {
            workoutSet.setNote(request.getNote());
        }
        if (request.getWeight() != null) {
            workoutSet.setWeight(request.getWeight());
        }
        if (request.getReps() != null) {
            workoutSet.setReps(request.getReps());
        }

        return workoutSetMapper.toDto(workoutSet);
    }

    @Transactional
    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workoutId, authentication.principal.id)")
    public void deleteSet(UUID workoutId, UUID workout_ex_id, UUID w_setId) {
        WorkoutSet workoutSet = workoutSetRepository
                .findByIdAndWorkoutExerciseIdAndWorkoutExerciseWorkoutId(w_setId, workout_ex_id, workoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Set not found"));
        workoutSetRepository.delete(workoutSet);
    }
}

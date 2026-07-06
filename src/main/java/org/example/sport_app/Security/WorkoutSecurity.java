package org.example.sport_app.Security;

import lombok.RequiredArgsConstructor;
import org.example.sport_app.Repository.ExerciseRepository;
import org.example.sport_app.Repository.WorkoutRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WorkoutSecurity {
    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    public Boolean isWorkoutOwner(UUID workoutId, UUID user_id) {
        return workoutRepository.existsByIdAndUserId(workoutId, user_id);
    }

    public Boolean isExerciseOwner(UUID exercise_id, UUID user_id){
        return exerciseRepository.existsByIdAndUserId(exercise_id, user_id);
    }

}

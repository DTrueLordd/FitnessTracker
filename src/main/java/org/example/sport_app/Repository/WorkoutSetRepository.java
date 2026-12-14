package org.example.sport_app.Repository;

import org.example.sport_app.Entity.WorkoutSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WorkoutSetRepository extends JpaRepository<WorkoutSet, UUID> {
    Optional<WorkoutSet> findByWorkoutExerciseIdAndId(UUID workoutExercise_id, UUID id);

    Optional<WorkoutSet> findByIdAndWorkoutExerciseIdAndWorkoutExerciseWorkoutId(
            UUID id,
            UUID workoutExerciseId,
            UUID workoutId
    );
}

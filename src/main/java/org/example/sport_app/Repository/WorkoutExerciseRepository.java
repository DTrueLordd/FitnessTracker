package org.example.sport_app.Repository;

import org.example.sport_app.Entity.WorkoutExercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, UUID> {

    @EntityGraph(attributePaths = {"exercise"})
    Page<WorkoutExercise> findAllByWorkoutId(UUID workout_id, Pageable pageable);

    @EntityGraph(attributePaths = {"exercise", "sets"})
    List<WorkoutExercise> findAllByWorkoutId(UUID workout_id);

    @EntityGraph(attributePaths = {"exercise", "sets"})
    Optional<WorkoutExercise> findByIdAndWorkoutId(UUID id, UUID workout_id);

    boolean existsByExerciseId(UUID exerciseId);
}

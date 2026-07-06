package org.example.sport_app.Repository;

import org.example.sport_app.Entity.WorkoutExercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, UUID> {

    public Page<WorkoutExercise> findAllByWorkoutId(UUID workout_id, Pageable pageable);
    public List<WorkoutExercise> findAllByWorkoutId(UUID workout_id);

    public Optional<WorkoutExercise> findByIdAndWorkoutId(UUID id, UUID workout_id);


}

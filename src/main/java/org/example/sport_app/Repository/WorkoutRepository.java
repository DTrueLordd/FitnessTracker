package org.example.sport_app.Repository;

import org.example.sport_app.Entity.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WorkoutRepository extends JpaRepository<Workout, UUID> {

    public Optional<Workout> findByIdAndUserId(UUID uuid, UUID user_id);

   public Page<Workout> findAllByUserId(UUID user_id, Pageable pageable);

   public Boolean existsByIdAndUserId(UUID id, UUID user_id);

}

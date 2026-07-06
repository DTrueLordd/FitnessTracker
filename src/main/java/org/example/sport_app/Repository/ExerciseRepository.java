package org.example.sport_app.Repository;

import org.example.sport_app.Entity.Exercise;
import org.example.sport_app.Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExerciseRepository extends JpaRepository<Exercise, UUID> {

  public Optional<Exercise> findByName(String name);

  public Boolean existsByName(String name);

  public Page<Exercise> findAllByUserIdOrUserIdIsNull(UUID user_id, Pageable pageable);

   public Boolean existsByIdAndUserId(UUID id, UUID user_id);
}

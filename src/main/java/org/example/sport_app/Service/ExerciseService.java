package org.example.sport_app.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.CustomExerciseRequest;
import org.example.sport_app.DTO.Request.UpdateCustomExerciseRequest;
import org.example.sport_app.DTO.Response.ExerciseDto;
import org.example.sport_app.Entity.Exercise;
import org.example.sport_app.Entity.User;
import org.example.sport_app.Exception.ResourceNotFoundException;
import org.example.sport_app.Mapper.ExerciseMapper;
import org.example.sport_app.Repository.ExerciseRepository;
import org.example.sport_app.Repository.UserRepository;
import org.example.sport_app.Repository.WorkoutExerciseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class ExerciseService {
    private final ExerciseRepository exerciseRepository;
    private final ExerciseMapper exerciseMapper;
    private final UserRepository userRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;

    public Exercise findByIdOrThrow(UUID uuid) {
        return exerciseRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));
    }

    public Page<ExerciseDto> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return exerciseRepository.findAll(pageable).map(exerciseMapper::toDto);
    }

    public Page<ExerciseDto> findAllByUserIdOrNull(UUID user_id, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return exerciseRepository.findAllByUserIdOrUserIdIsNull(user_id, pageable).map(exerciseMapper::toDto);
    }

    @Transactional
    public ExerciseDto addCustomExercise(CustomExerciseRequest request, UUID uuid) {
        User user = userRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Exercise exercise = new Exercise();
        exercise.setName(request.getName().trim());
        exercise.setDescription(request.getDescription());
        exercise.setUser(user);
        exercise.setMuscles(request.getMuscles());

        exercise = exerciseRepository.save(exercise);
        return exerciseMapper.toDto(exercise);
    }

    @Transactional
    @PreAuthorize("@workoutSecurity.isExerciseOwner(#custom_ex_id, authentication.principal.id)")
    public ExerciseDto updateCustomExercise(UUID custom_ex_id, UpdateCustomExerciseRequest request) {
        Exercise exercise = exerciseRepository.findById(custom_ex_id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));

        if (request.getDescription() != null) {
            exercise.setDescription(request.getDescription());
        }
        if (request.getName() != null) {
            exercise.setName(request.getName().trim());
        }
        if (request.getMuscles() != null) {
            exercise.setMuscles(request.getMuscles());
        }

        return exerciseMapper.toDto(exercise);
    }

    @Transactional
    @PreAuthorize("@workoutSecurity.isExerciseOwner(#custom_ex_id, authentication.principal.id)")
    public void deleteCustomExercise(UUID custom_ex_id) {
        if (!exerciseRepository.existsById(custom_ex_id)) {
            throw new ResourceNotFoundException("Exercise not found");
        }
        if (workoutExerciseRepository.existsByExerciseId(custom_ex_id)) {
            throw new IllegalStateException("Exercise is used in workouts and cannot be deleted");
        }
        exerciseRepository.deleteById(custom_ex_id);
    }
}

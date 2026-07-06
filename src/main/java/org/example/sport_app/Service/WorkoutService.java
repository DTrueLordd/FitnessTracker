package org.example.sport_app.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.UpdateWorkoutRequest;
import org.example.sport_app.DTO.Request.WorkoutRequest;
import org.example.sport_app.DTO.Response.FullWorkoutResponse;
import org.example.sport_app.DTO.Response.WorkoutDto;
import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.Entity.User;
import org.example.sport_app.Entity.Workout;
import org.example.sport_app.Entity.WorkoutExercise;
import org.example.sport_app.Exception.ResourceNotFoundException;
import org.example.sport_app.Mapper.WorkoutMapper;
import org.example.sport_app.Repository.UserRepository;
import org.example.sport_app.Repository.WorkoutRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor

public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final WorkoutMapper workoutMapper;
    private final WorkoutExerciseService workoutExerciseService;
    private final UserRepository userRepository;




    private Workout getUserWorkout(UUID workoutId, UUID user_id) {
        return workoutRepository.findByIdAndUserId(workoutId, user_id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found"));
    }


    public Page<WorkoutDto> getAllByUserId(UUID user_id, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return workoutRepository.findAllByUserId(user_id, pageable).map(workoutMapper::toDto);
    }


    @Transactional
    public WorkoutDto createWorkout(UUID user_id, WorkoutRequest request) {
        User user = userRepository.findById(user_id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));


        Workout workout = new Workout();
        workout.setNote(
                request.getNote() != null ? request.getNote() : "No note"
        );
        workout.setDate(
                request.getDate() != null ? request.getDate() : LocalDate.now()
        );
        workout.setUser(user);
        return workoutMapper.toDto(workoutRepository.save(workout));
    }


    @Transactional
    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workoutId, authentication.principal.id)")
    public WorkoutDto updateWorkout(UUID workoutId, UpdateWorkoutRequest request) {

        Workout workout = workoutRepository.findById(workoutId).orElseThrow(() -> new ResourceNotFoundException("Workout not found"));
        workout.setNote(request.getNote());
        workout.setDate(request.getDate());


        return workoutMapper.toDto(workout);
    }

    public Page<WorkoutDto> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Workout> workoutPage = workoutRepository.findAll(pageable);

        List<Workout> workoutList = workoutPage.stream().toList();
        List<WorkoutDto> dtoList = workoutMapper.toDtos(workoutList);




        return new PageImpl<>(dtoList, pageable, workoutPage.getTotalElements());
    }



    @PreAuthorize("@workoutSecurity.isWorkoutOwner(#workoutId, authentication.principal.id)")
    public FullWorkoutResponse getWorkoutDetails(UUID workoutId) {
        Workout workout = workoutRepository.findById(workoutId).orElseThrow(
                () -> new ResourceNotFoundException("Workout not found"));


        return new FullWorkoutResponse(workoutMapper.toDto(workout),
                workoutExerciseService.getWorkoutExercises(workoutId)
        );
    }


}

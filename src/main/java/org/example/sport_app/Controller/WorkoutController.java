package org.example.sport_app.Controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.UpdateWorkoutRequest;
import org.example.sport_app.DTO.Request.WorkoutRequest;
import org.example.sport_app.DTO.Response.FullWorkoutResponse;
import org.example.sport_app.DTO.Response.WorkoutDto;
import org.example.sport_app.JWT.UserPrincipal;
import org.example.sport_app.Service.WorkoutService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workouts")
@AllArgsConstructor
@Tag(name = "Workouts", description = "Управление тренировками пользователя")
public class WorkoutController {

    private final WorkoutService workoutService;

    @GetMapping
    public ResponseEntity<Page<WorkoutDto>> getAllUserWorkouts(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(workoutService.getAllByUserId(userPrincipal.getId(), page, size));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<FullWorkoutResponse> getFullWorkoutDetails(@PathVariable UUID uuid) {
        return ResponseEntity.ok(workoutService.getWorkoutDetails(uuid));
    }

    @PostMapping
    public ResponseEntity<WorkoutDto> postWorkout(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody WorkoutRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workoutService.createWorkout(userPrincipal.getId(), request));
    }

    @PatchMapping("/{uuid}")
    public ResponseEntity<WorkoutDto> patchWorkout(
            @PathVariable UUID uuid,
            @Valid @RequestBody UpdateWorkoutRequest request) {
        return ResponseEntity.ok(workoutService.updateWorkout(uuid, request));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteWorkout(@PathVariable UUID uuid) {
        workoutService.deleteWorkout(uuid);
        return ResponseEntity.noContent().build();
    }
}


package org.example.sport_app.Controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.WorkoutExerciseRequest;
import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.Service.WorkoutExerciseService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workouts/{workout_id}/exercises")
@AllArgsConstructor
@Tag(name = "Workout Exercises", description = "Упражнения внутри тренировки")
public class WorkoutExerciseController {
    private final WorkoutExerciseService workoutExerciseService;

    @PostMapping
    public ResponseEntity<WorkoutExerciseDto> addWorkoutExercise(
            @PathVariable UUID workout_id,
            @Valid @RequestBody WorkoutExerciseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workoutExerciseService.addExerciseToWorkout(workout_id, request));
    }

    @GetMapping
    public ResponseEntity<Page<WorkoutExerciseDto>> getAllWorkoutExercises(
            @PathVariable UUID workout_id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(workoutExerciseService.getWorkoutExercises(workout_id, page, size));
    }

    @GetMapping("/{workout_ex_id}")
    public ResponseEntity<WorkoutExerciseDto> getWorkoutExercise(
            @PathVariable UUID workout_id,
            @PathVariable UUID workout_ex_id) {
        return ResponseEntity.ok(workoutExerciseService.getWorkoutExercise(workout_id, workout_ex_id));
    }

    @DeleteMapping("/{workout_ex_id}")
    public ResponseEntity<Void> deleteWorkoutExercise(
            @PathVariable UUID workout_id,
            @PathVariable UUID workout_ex_id) {
        workoutExerciseService.deleteWorkoutExercise(workout_id, workout_ex_id);
        return ResponseEntity.noContent().build();
    }
}


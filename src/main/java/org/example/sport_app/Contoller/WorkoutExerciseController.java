package org.example.sport_app.Contoller;

import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.WorkoutExerciseRequest;
import org.example.sport_app.DTO.Request.WorkoutSetRequest;
import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.Service.WorkoutExerciseService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/workouts/{workout_id}/exercises/")
@AllArgsConstructor
public class WorkoutExerciseController {
    private final WorkoutExerciseService workoutExerciseService;

    @PostMapping
    public ResponseEntity<WorkoutExerciseDto> addWorkoutExercise(
            @PathVariable UUID workout_id,
            @RequestBody WorkoutExerciseRequest request) {
        return ResponseEntity.ok(workoutExerciseService.addExerciseToWorkout(workout_id, request));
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
            @PathVariable UUID workout_ex_id){

        return ResponseEntity.ok(
                workoutExerciseService.getWorkoutExercise(workout_id, workout_ex_id));
    }

}

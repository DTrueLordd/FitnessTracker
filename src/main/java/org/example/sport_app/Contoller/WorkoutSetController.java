package org.example.sport_app.Contoller;

import lombok.AllArgsConstructor;

import org.example.sport_app.DTO.Request.UpdateWorkoutSetRequest;
import org.example.sport_app.DTO.Request.WorkoutSetRequest;
import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.DTO.Response.WorkoutSetDto;
import org.example.sport_app.Mapper.WorkoutSetMapper;
import org.example.sport_app.Service.WorkoutExerciseService;
import org.example.sport_app.Service.WorkoutSetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("api/v1/workouts/{workout_id}/exercises/{workout_ex_id}/sets")
public class WorkoutSetController {
    private final WorkoutSetService workoutSetService;
    private final WorkoutExerciseService workoutExerciseService;


    @PostMapping()
    public ResponseEntity<WorkoutSetDto> addSet(
            @PathVariable UUID workout_id,
            @PathVariable UUID workout_ex_id,
            @RequestBody WorkoutSetRequest request){
        return ResponseEntity.ok(workoutSetService.addNewSetToWorkoutExercise(workout_id, workout_ex_id, request));
    }

    @GetMapping("/{set_id}")
    public ResponseEntity<WorkoutSetDto> getSet(
            @PathVariable UUID workout_id,
            @PathVariable UUID workout_ex_id,
            @PathVariable UUID set_id){
       return ResponseEntity.ok(workoutSetService.findById(workout_id, workout_ex_id, set_id));
    }

    @PatchMapping("/{set_id}")
    public ResponseEntity<WorkoutSetDto> patchSet(
            @PathVariable UUID workout_id,
            @PathVariable UUID workout_ex_id,
            @PathVariable UUID set_id,
            @RequestBody UpdateWorkoutSetRequest request
    ){
        return ResponseEntity.ok(workoutSetService.updateSet(workout_id, workout_ex_id, set_id, request));
    }
}

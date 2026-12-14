package org.example.sport_app.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.CustomExerciseRequest;
import org.example.sport_app.DTO.Request.UpdateCustomExerciseRequest;
import org.example.sport_app.DTO.Response.ExerciseDto;
import org.example.sport_app.JWT.UserPrincipal;
import org.example.sport_app.Service.ExerciseService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/exercises")
@Tag(name = "Exercises", description = "Справочник упражнений и кастомные упражнения пользователя")
public class ExerciseController {

    private final ExerciseService exerciseService;

    @GetMapping
    @Operation(summary = "Получить список упражнений", description = "Возвращает общие упражнения (и кастомные текущего пользователя, если авторизован)")
    public ResponseEntity<Page<ExerciseDto>> getAllExercises(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        UUID user_id = userPrincipal != null ? userPrincipal.getId() : null;
        return ResponseEntity.ok(exerciseService.findAllByUserIdOrNull(user_id, page, size));
    }

    @PostMapping("/custom")
    public ResponseEntity<ExerciseDto> addCustomExercise(
            @Valid @RequestBody CustomExerciseRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(exerciseService.addCustomExercise(request, userPrincipal.getId()));
    }

    @PatchMapping("/custom/{custom_ex_id}")
    public ResponseEntity<ExerciseDto> patchCustomExercise(
            @PathVariable UUID custom_ex_id,
            @Valid @RequestBody UpdateCustomExerciseRequest request) {
        return ResponseEntity.ok(exerciseService.updateCustomExercise(custom_ex_id, request));
    }

    @DeleteMapping("/custom/{custom_ex_id}")
    public ResponseEntity<Void> deleteCustomExercise(@PathVariable UUID custom_ex_id) {
        exerciseService.deleteCustomExercise(custom_ex_id);
        return ResponseEntity.noContent().build();
    }
}


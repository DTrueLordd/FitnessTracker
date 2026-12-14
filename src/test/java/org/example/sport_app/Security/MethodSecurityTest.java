package org.example.sport_app.Security;

import org.example.sport_app.DTO.Response.WorkoutDto;
import org.example.sport_app.Entity.Workout;
import org.example.sport_app.JWT.UserPrincipal;
import org.example.sport_app.Mapper.WorkoutMapper;
import org.example.sport_app.Repository.ExerciseRepository;
import org.example.sport_app.Repository.UserRepository;
import org.example.sport_app.Repository.WorkoutRepository;
import org.example.sport_app.Service.WorkoutExerciseService;
import org.example.sport_app.Service.WorkoutService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(classes = {
        MethodSecurityTest.MethodSecurityConfig.class,
        WorkoutSecurity.class,
        WorkoutService.class
})
class MethodSecurityTest {

    @Configuration
    @EnableMethodSecurity
    static class MethodSecurityConfig {
    }

    @Autowired
    private WorkoutService workoutService;

    @MockitoBean
    private WorkoutRepository workoutRepository;

    @MockitoBean
    private ExerciseRepository exerciseRepository;

    @MockitoBean
    private WorkoutMapper workoutMapper;

    @MockitoBean
    private WorkoutExerciseService workoutExerciseService;

    @MockitoBean
    private UserRepository userRepository;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(UUID userId) {
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        var principal = new UserPrincipal(userId, authorities);
        var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void preAuthorizeBlocksNonOwnerAndAllowsOwner() {
        UUID ownerId = UUID.randomUUID();
        UUID strangerId = UUID.randomUUID();
        UUID workoutId = UUID.randomUUID();

        Workout workout = new Workout();
        workout.setId(workoutId);

        when(workoutRepository.existsByIdAndUserId(workoutId, strangerId)).thenReturn(false);
        when(workoutRepository.existsByIdAndUserId(workoutId, ownerId)).thenReturn(true);
        when(workoutRepository.findById(workoutId)).thenReturn(Optional.of(workout));
        when(workoutMapper.toDto(workout)).thenReturn(new WorkoutDto());
        when(workoutExerciseService.getWorkoutExercises(workoutId)).thenReturn(List.of());

        authenticateAs(strangerId);
        assertThrows(AccessDeniedException.class, () -> workoutService.getWorkoutDetails(workoutId));

        authenticateAs(ownerId);
        assertDoesNotThrow(() -> workoutService.getWorkoutDetails(workoutId));
    }
}


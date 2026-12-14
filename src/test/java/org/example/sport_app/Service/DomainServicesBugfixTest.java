package org.example.sport_app.Service;

import org.example.sport_app.DTO.Request.ConvertRequest;
import org.example.sport_app.DTO.Request.UpdateWorkoutRequest;
import org.example.sport_app.DTO.Request.UpdateWorkoutSetRequest;
import org.example.sport_app.DTO.Request.WorkoutExerciseRequest;
import org.example.sport_app.DTO.Request.WorkoutSetRequest;
import org.example.sport_app.DTO.Response.WorkoutDto;
import org.example.sport_app.DTO.Response.WorkoutExerciseDto;
import org.example.sport_app.DTO.Response.WorkoutSetDto;
import org.example.sport_app.Entity.Exercise;
import org.example.sport_app.Entity.User;
import org.example.sport_app.Entity.Workout;
import org.example.sport_app.Entity.WorkoutExercise;
import org.example.sport_app.Entity.WorkoutSet;
import org.example.sport_app.Enum.Muscle;
import org.example.sport_app.Enum.UserRole;
import org.example.sport_app.Exception.ResourceNotFoundException;
import org.example.sport_app.JWT.JwtUtils;
import org.example.sport_app.Mapper.WorkoutExerciseMapper;
import org.example.sport_app.Mapper.WorkoutMapper;
import org.example.sport_app.Mapper.WorkoutSetMapper;
import org.example.sport_app.Repository.ExerciseRepository;
import org.example.sport_app.Repository.UserRepository;
import org.example.sport_app.Repository.WorkoutExerciseRepository;
import org.example.sport_app.Repository.WorkoutRepository;
import org.example.sport_app.Repository.WorkoutSetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainServicesBugfixTest {

    @Mock
    private WorkoutExerciseRepository workoutExerciseRepository;
    @Mock
    private WorkoutExerciseMapper workoutExerciseMapper;
    @Mock
    private WorkoutRepository workoutRepository;
    @Mock
    private ExerciseService exerciseService;
    @Mock
    private WorkoutMapper workoutMapper;
    @Mock
    private UserRepository userRepository;
    @Mock
    private WorkoutSetRepository workoutSetRepository;
    @Mock
    private WorkoutSetMapper workoutSetMapper;
    @Mock
    private ExerciseRepository exerciseRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void addExerciseToWorkoutAssignsExerciseAndRejectsOtherUsersCustomExercise() {
        WorkoutExerciseService service = new WorkoutExerciseService(
                workoutExerciseRepository, workoutExerciseMapper, workoutRepository, exerciseService);

        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        UUID workoutId = UUID.randomUUID();
        UUID globalExerciseId = UUID.randomUUID();
        UUID privateExerciseId = UUID.randomUUID();

        User owner = User.builder().id(ownerId).role(UserRole.ROLE_USER).build();
        User otherUser = User.builder().id(otherUserId).role(UserRole.ROLE_USER).build();

        Workout workout = new Workout();
        workout.setId(workoutId);
        workout.setUser(owner);

        Exercise globalExercise = new Exercise("Bench Press");
        globalExercise.setId(globalExerciseId);
        globalExercise.setMuscles(Set.of(Muscle.CHEST));

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.of(workout));
        when(exerciseService.findByIdOrThrow(globalExerciseId)).thenReturn(globalExercise);
        when(workoutExerciseRepository.save(any(WorkoutExercise.class))).thenAnswer(inv -> inv.getArgument(0));
        when(workoutExerciseMapper.toDto(any(WorkoutExercise.class))).thenReturn(new WorkoutExerciseDto());

        WorkoutExerciseRequest validReq = new WorkoutExerciseRequest();
        validReq.setExerciseId(globalExerciseId);
        service.addExerciseToWorkout(workoutId, validReq);

        ArgumentCaptor<WorkoutExercise> savedCaptor = ArgumentCaptor.forClass(WorkoutExercise.class);
        verify(workoutExerciseRepository).save(savedCaptor.capture());
        assertNotNull(savedCaptor.getValue().getExercise());
        assertEquals(globalExerciseId, savedCaptor.getValue().getExercise().getId());

        Exercise privateExercise = new Exercise("Secret Move");
        privateExercise.setId(privateExerciseId);
        privateExercise.setUser(otherUser);
        when(exerciseService.findByIdOrThrow(privateExerciseId)).thenReturn(privateExercise);

        WorkoutExerciseRequest forbiddenReq = new WorkoutExerciseRequest();
        forbiddenReq.setExerciseId(privateExerciseId);
        assertThrows(AccessDeniedException.class, () -> service.addExerciseToWorkout(workoutId, forbiddenReq));
    }

    @Test
    void getWorkoutExerciseEnforcesWorkoutScope() {
        WorkoutExerciseService service = new WorkoutExerciseService(
                workoutExerciseRepository, workoutExerciseMapper, workoutRepository, exerciseService);

        UUID workoutId = UUID.randomUUID();
        UUID otherWorkoutExId = UUID.randomUUID();

        when(workoutExerciseRepository.findByIdAndWorkoutId(otherWorkoutExId, workoutId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getWorkoutExercise(workoutId, otherWorkoutExId));
    }

    @Test
    void patchWorkoutPreservesUnspecifiedFields() {
        WorkoutExerciseService weService = new WorkoutExerciseService(
                workoutExerciseRepository, workoutExerciseMapper, workoutRepository, exerciseService);
        WorkoutService workoutService = new WorkoutService(workoutRepository, workoutMapper, weService, userRepository);

        UUID workoutId = UUID.randomUUID();
        LocalDate originalDate = LocalDate.of(2026, 12, 10);
        Workout workout = new Workout();
        workout.setId(workoutId);
        workout.setDate(originalDate);
        workout.setNote("Leg day");

        UpdateWorkoutRequest patch = new UpdateWorkoutRequest();
        patch.setNote("Heavy leg day");
        // date deliberately null

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.of(workout));
        when(workoutMapper.toDto(workout)).thenReturn(new WorkoutDto());

        workoutService.updateWorkout(workoutId, patch);

        assertEquals("Heavy leg day", workout.getNote());
        assertEquals(originalDate, workout.getDate());
    }

    @Test
    void updateSetPreservesWeightWhenOmittedAndScopesByWorkout() {
        WorkoutSetService setService = new WorkoutSetService(
                workoutSetRepository, workoutSetMapper, workoutExerciseRepository);

        UUID workoutId = UUID.randomUUID();
        UUID workoutExId = UUID.randomUUID();
        UUID setId = UUID.randomUUID();

        WorkoutSet existing = new WorkoutSet();
        existing.setId(setId);
        existing.setReps(8);
        existing.setWeight(100f);
        existing.setNote("Clean");

        when(workoutSetRepository.findByIdAndWorkoutExerciseIdAndWorkoutExerciseWorkoutId(setId, workoutExId, workoutId))
                .thenReturn(Optional.of(existing));
        when(workoutSetMapper.toDto(existing)).thenReturn(new WorkoutSetDto());

        UpdateWorkoutSetRequest req = new UpdateWorkoutSetRequest();
        req.setReps(10); // weight omitted (null)

        setService.updateSet(workoutId, workoutExId, setId, req);

        assertEquals(10, existing.getReps());
        assertEquals(100f, existing.getWeight());
        assertEquals("Clean", existing.getNote());
    }

    @Test
    void createSetCopiesNoteAndDefaultsNullWeightToZero() {
        WorkoutSetService setService = new WorkoutSetService(
                workoutSetRepository, workoutSetMapper, workoutExerciseRepository);

        UUID workoutId = UUID.randomUUID();
        UUID workoutExId = UUID.randomUUID();
        WorkoutExercise we = new WorkoutExercise();
        we.setId(workoutExId);
        we.setSets(new java.util.ArrayList<>());

        when(workoutExerciseRepository.findByIdAndWorkoutId(workoutExId, workoutId))
                .thenReturn(Optional.of(we));
        when(workoutSetRepository.save(any(WorkoutSet.class))).thenAnswer(inv -> inv.getArgument(0));
        when(workoutSetMapper.toDto(any(WorkoutSet.class))).thenReturn(new WorkoutSetDto());

        WorkoutSetRequest req = new WorkoutSetRequest(15, null, "Bodyweight");
        setService.addNewSetToWorkoutExercise(workoutId, workoutExId, req);

        ArgumentCaptor<WorkoutSet> captor = ArgumentCaptor.forClass(WorkoutSet.class);
        verify(workoutSetRepository).save(captor.capture());
        assertEquals(0f, captor.getValue().getWeight());
        assertEquals("Bodyweight", captor.getValue().getNote());
    }

    @Test
    void deleteCustomExerciseThrowsConflictWhenUsedInWorkout() {
        ExerciseService service = new ExerciseService(
                exerciseRepository, null, userRepository, workoutExerciseRepository);

        UUID exerciseId = UUID.randomUUID();
        when(exerciseRepository.existsById(exerciseId)).thenReturn(true);
        when(workoutExerciseRepository.existsByExerciseId(exerciseId)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.deleteCustomExercise(exerciseId));
        verify(exerciseRepository, never()).deleteById(any());
    }

    @Test
    void convertToFullUserNormalizesEmailAndClearsExpiration() {
        JwtUtils jwtUtils = new JwtUtils("mySuperSecretKeyThatIsAtLeast256BitsLong!", 3_600_000L, 86_400_000L);
        UserService userService = new UserService(userRepository, passwordEncoder, jwtUtils);

        UUID userId = UUID.randomUUID();
        User tempUser = User.builder()
                .id(userId)
                .role(UserRole.ROLE_TEMP_USER)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .build();

        ConvertRequest req = new ConvertRequest();
        req.setEmail("  User@Example.COM ");
        req.setPassword("secret123");

        when(userRepository.findById(userId)).thenReturn(Optional.of(tempUser));
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");

        Map<String, String> result = userService.convertToFullUser(userId, req);

        assertEquals("user@example.com", tempUser.getEmail());
        assertEquals(UserRole.ROLE_USER, tempUser.getRole());
        assertTrue(tempUser.isConverted());
        assertNull(tempUser.getExpiresAt());
        assertNotNull(result.get("token"));
    }
}


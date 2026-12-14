package org.example.sport_app.dbConfigs;

import lombok.AllArgsConstructor;
import org.example.sport_app.Entity.*;
import org.example.sport_app.Enum.Muscle;
import org.example.sport_app.Enum.UserRole;
import org.example.sport_app.Repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@Component
public class ExerciseSeeder implements CommandLineRunner {
    private final ExerciseRepository exerciseRepository;
    private final WorkoutRepository workoutRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final WorkoutSetRepository workoutSetRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;


    @Override
    public void run(String... args) throws Exception {

        if (exerciseRepository.count() > 0) {
            return;
        }

        Exercise benchEx = new Exercise("Bench Press");
        benchEx.setMuscles(Set.of(Muscle.CHEST, Muscle.TRICEPS, Muscle.SHOULDERS));

        Exercise deadliftEx = new Exercise("Deadlift");
        deadliftEx.setMuscles(Set.of(Muscle.BACK, Muscle.LEGS));

        Exercise squatEx = new Exercise("Squat");
        squatEx.setMuscles(Set.of(Muscle.LEGS, Muscle.ABS));

        List<Exercise> exercises = List.of(benchEx, deadliftEx, squatEx);

        exerciseRepository.saveAll(exercises);


        User user = new User();
        user.setConverted(false);
        user.setEmail("test@mail.ru");
        user.setPasswordHash(encoder.encode("12345"));
        user.setRole(UserRole.ROLE_TEMP_USER);
        user.setExpiresAt(LocalDateTime.now().plusDays(7));

        userRepository.save(user);


        // ------------------------
// Workout 1
// ------------------------

        Workout workout1 = new Workout();
        workout1.setUser(user);
        workout1.setDate(LocalDate.now());
        workout1.setNote("Push day");
        workoutRepository.save(workout1);

        WorkoutExercise bench = new WorkoutExercise();
        bench.setWorkout(workout1);
        bench.setExercise(exercises.get(0));
        bench.setSets(new ArrayList<>());

        WorkoutSet benchSet1 = new WorkoutSet();
        benchSet1.setWeight(60f);
        benchSet1.setReps(10);

        WorkoutSet benchSet2 = new WorkoutSet();
        benchSet2.setWeight(70f);
        benchSet2.setReps(8);

        WorkoutSet benchSet3 = new WorkoutSet();
        benchSet3.setWeight(75f);
        benchSet3.setReps(6);

        bench.addSet(benchSet1);
        bench.addSet(benchSet2);
        bench.addSet(benchSet3);

        workoutExerciseRepository.save(bench);

        WorkoutExercise squat = new WorkoutExercise();
        squat.setWorkout(workout1);
        squat.setExercise(exercises.get(2));
        squat.setSets(new ArrayList<>());

        WorkoutSet squatSet1 = new WorkoutSet();
        squatSet1.setWeight(80f);
        squatSet1.setReps(10);

        WorkoutSet squatSet2 = new WorkoutSet();
        squatSet2.setWeight(90f);
        squatSet2.setReps(8);

        squat.addSet(squatSet1);
        squat.addSet(squatSet2);

        workoutExerciseRepository.save(squat);

// ------------------------
// Workout 2
// ------------------------

        Workout workout2 = new Workout();
        workout2.setUser(user);
        workout2.setDate(LocalDate.now().minusDays(2));
        workout2.setNote("Pull day");
        workoutRepository.save(workout2);

        WorkoutExercise deadlift = new WorkoutExercise();
        deadlift.setWorkout(workout2);
        deadlift.setExercise(exercises.get(1));
        deadlift.setSets(new ArrayList<>());

        WorkoutSet deadliftSet1 = new WorkoutSet();
        deadliftSet1.setWeight(100f);
        deadliftSet1.setReps(8);

        WorkoutSet deadliftSet2 = new WorkoutSet();
        deadliftSet2.setWeight(110f);
        deadliftSet2.setReps(6);

        deadlift.addSet(deadliftSet1);
        deadlift.addSet(deadliftSet2);

        workoutExerciseRepository.save(deadlift);

        WorkoutExercise bench2 = new WorkoutExercise();
        bench2.setWorkout(workout2);
        bench2.setExercise(exercises.get(0));
        bench2.setSets(new ArrayList<>());

        WorkoutSet bench2Set1 = new WorkoutSet();
        bench2Set1.setWeight(65f);
        bench2Set1.setReps(10);

        WorkoutSet bench2Set2 = new WorkoutSet();
        bench2Set2.setWeight(75f);
        bench2Set2.setReps(8);

        WorkoutSet bench2Set3 = new WorkoutSet();
        bench2Set3.setWeight(80f);
        bench2Set3.setReps(6);

        bench2.addSet(bench2Set1);
        bench2.addSet(bench2Set2);
        bench2.addSet(bench2Set3);

        workoutExerciseRepository.save(bench2);

        WorkoutExercise squat2 = new WorkoutExercise();
        squat2.setWorkout(workout2);
        squat2.setExercise(exercises.get(2));
        squat2.setSets(new ArrayList<>());

        WorkoutSet squat2Set1 = new WorkoutSet();
        squat2Set1.setWeight(85f);
        squat2Set1.setReps(10);

        WorkoutSet squat2Set2 = new WorkoutSet();
        squat2Set2.setWeight(95f);
        squat2Set2.setReps(8);

        squat2.addSet(squat2Set1);
        squat2.addSet(squat2Set2);

        workoutExerciseRepository.save(squat2);


    }
}

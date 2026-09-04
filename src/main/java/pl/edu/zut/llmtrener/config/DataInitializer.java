package pl.edu.zut.llmtrener.config;

import org.springframework.boot.CommandLineRunner;
import pl.edu.zut.llmtrener.entities.*;
import pl.edu.zut.llmtrener.repositories.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataInitializer implements CommandLineRunner {

    private final ExerciseRepository exerciseRepository;
    private final HealthStatusRepository healthStatusRepository;
    private final UserRepository userRepository;

    public DataInitializer(ExerciseRepository exerciseRepository,
                           HealthStatusRepository healthStatusRepository,
                           UserRepository userRepository) {
        this.exerciseRepository = exerciseRepository;
        this.healthStatusRepository = healthStatusRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (exerciseRepository.count() > 0) {
            System.out.println("Skipping exercises initialization.");
            return;
        } else {
            List<Exercise> exercises = new ArrayList<>();
            exercises.add(new Exercise("Push-ups", "A basic upper body exercise.", "Strength", "Chest, Triceps", "Beginner", 4.0f, false));
            exercises.add(new Exercise("Sit-ups", "A basic core exercise.", "Strength", "Abdominals", "Beginner", 4.0f, false));
            exercises.add(new Exercise("Squats", "A basic lower body exercise.", "Strength", "Quadriceps, Glutes", "Beginner", 5.0f, false));
            exercises.add(new Exercise("Jumping Jacks", "A full body aerobic exercise.", "Cardio", "Full Body", "Beginner", 8.0f, false));
            exercises.add(new Exercise ("Running", "A cardiovascular exercise that improves endurance.", "Cardio", "Legs, Core", "Intermediate", 12.0f, false));
            exerciseRepository.saveAll(exercises);
        }
        if (userRepository.count() > 0) {
            System.out.println("Skipping users initialization.");
            return;
        } else {
            List<User> users = new ArrayList<>();
            users.add(new User(1, "John Doe", "john.doe@example.com", "password", "Male", 30, 180, 75));
            users.add(new User(2, "Jane Smith", "jane.smith@example.com", "password", "Female", 25, 165, 60));
            userRepository.saveAll(users);
        }
        if (healthStatusRepository.count() > 0) {
            System.out.println("Skipping health status initialization.");
            return;
        } else {
            List<User> users = userRepository.findAll();
            List<HealthStatus> healthStatuses = new ArrayList<>();
            Random random = new Random();
            for (User user : users) {
                for (int i = 0; i < 5; i++) {
                    healthStatuses.add(new HealthStatus(user, java.time.LocalDate.now().minusDays(random.nextInt(10) + 1), random.nextInt(10) + 1, random.nextInt(10) + 1, random.nextInt(10) + 1));
                }
            }
            healthStatusRepository.saveAll(healthStatuses);
        }
        System.out.println("Data initialization completed.");
    }
}
package pl.edu.zut.llmtrener.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.entities.HealthStatus;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.entities.WorkoutDay;
import pl.edu.zut.llmtrener.entities.WorkoutExercise;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.entities.enums.ExerciseCategory;
import pl.edu.zut.llmtrener.entities.enums.FitnessGoal;
import pl.edu.zut.llmtrener.entities.enums.Gender;
import pl.edu.zut.llmtrener.entities.enums.MuscleGroup;
import pl.edu.zut.llmtrener.entities.enums.Role;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;
import pl.edu.zut.llmtrener.repositories.HealthStatusRepository;
import pl.edu.zut.llmtrener.repositories.UserRepository;
import pl.edu.zut.llmtrener.repositories.WorkoutDayRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final HealthStatusRepository healthStatusRepository;
    private final WorkoutDayRepository workoutDayRepository;
    private final Random random = new Random();
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public DataInitializer(ExerciseRepository exerciseRepository, UserRepository userRepository, HealthStatusRepository healthStatusRepository, WorkoutDayRepository workoutDayRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
        this.healthStatusRepository = healthStatusRepository;
        this.workoutDayRepository = workoutDayRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @Override
    public void run(String... args) {
        if (exerciseRepository.count() > 0 || userRepository.count() > 0) {
            return;
        }

        List<Exercise> exercises = createExercises();
        List<User> users = createUsers();
        createHealthStatuses(users);
        createWorkoutDays(users, exercises);
    }

    private void createWorkoutDays(List<User> users, List<Exercise> exercises) {
        for (User user : users) {
            for (int i = 0; i < 5; i++) {
                WorkoutDay day;
                if (i < 3) {
                    day = new WorkoutDay(user, LocalDate.now().minusDays(7 - i * 3), "Trening " + (i + 1), WorkoutStatus.COMPLETED, random.nextInt(4) + 6, "Dobry trening");
                } else {
                    day = new WorkoutDay(user, LocalDate.now().plusDays((i - 2) * 2), "Trening " + (i + 1), WorkoutStatus.PLANNED, null, null);
                }

                int exerciseCount = random.nextInt(3) + 3;
                for (int j = 0; j < exerciseCount; j++) {
                    Exercise exercise = exercises.get(random.nextInt(exercises.size()));
                    day.getExercises().add(new WorkoutExercise(day, exercise, 3, 10, 0.0, null));
                }

                workoutDayRepository.save(day);
            }
        }
    }

    private void createHealthStatuses(List<User> users) {
        for (User user : users) {
            for (int i = 0; i < 10; i++) {
                LocalDate date = LocalDate.now().minusDays(i);
                int wellbeing = random.nextInt(6) + 4;
                int sleepQuality = random.nextInt(6) + 4;
                int physicalExhaustion = random.nextInt(6) + 4;
                healthStatusRepository.save(new HealthStatus(user, date, wellbeing, sleepQuality, physicalExhaustion));
            }
        }
    }

    private List<User> createUsers() {
        List<User> users = List.of(
                new User(null, "Adam Kowalski", "adas@example.com", bCryptPasswordEncoder.encode("adampass"), Gender.MALE, LocalDate.of(1995, 5, 10), 180, 80.5, FitnessGoal.MUSCLE_GAIN, AdvancementLevel.INTERMEDIATE, Role.USER),
                new User(null, "Ewa Nowak", "ewa@example.com", bCryptPasswordEncoder.encode("ewapass"), Gender.FEMALE, LocalDate.of(1998, 11, 20), 165, 58.0, FitnessGoal.FAT_LOSS, AdvancementLevel.BEGINNER, Role.USER),
                new User(null, "Tomasz Wiśniewski", "tomasz@example.com", bCryptPasswordEncoder.encode("tomaszpass"), Gender.MALE, LocalDate.of(1990, 2, 15), 185, 95.0, FitnessGoal.FAT_LOSS, AdvancementLevel.BEGINNER, Role.USER),
                new User(null, "Katarzyna Wójcik", "kasia@example.com", bCryptPasswordEncoder.encode("katarzynapass"), Gender.FEMALE, LocalDate.of(2001, 7, 8), 170, 65.0, FitnessGoal.GENERAL_FITNESS, AdvancementLevel.INTERMEDIATE, Role.USER),
                new User(null, "Michał Kamiński", "michal@example.com", bCryptPasswordEncoder.encode("michalpass"), Gender.MALE, LocalDate.of(1992, 12, 1), 178, 85.0, FitnessGoal.MUSCLE_GAIN, AdvancementLevel.ADVANCED, Role.USER),
                new User(null, "admin", "admin@example.com", bCryptPasswordEncoder.encode("admin1"), Gender.FEMALE, LocalDate.of(2002, 12, 7), 165, 75.0, FitnessGoal.GENERAL_FITNESS, AdvancementLevel.BEGINNER, Role.ADMIN)
        );
        return userRepository.saveAll(users);
    }

    private List<Exercise> createExercises() {
        List<Exercise> exercises = List.of(
                new Exercise("Pompki", "Klasyczne pompki w podporze przodem", ExerciseCategory.STRENGTH, MuscleGroup.CHEST, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),
                new Exercise("Wyciskanie sztangi", "Wyciskanie sztangi leżąc na ławce płaskiej", ExerciseCategory.STRENGTH, MuscleGroup.CHEST, AdvancementLevel.INTERMEDIATE, 6.0, Equipment.GYM),
                new Exercise("Przysiady z masą ciała", "Klasyczne przysiady bez obciążenia", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 5.0, Equipment.NONE),
                new Exercise("Martwy ciąg", "Podnoszenie sztangi z ziemi", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.ADVANCED, 6.0, Equipment.GYM),
                new Exercise("Podciąganie na drążku", "Podciąganie nachwytem", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.INTERMEDIATE, 8.0, Equipment.BASIC),
                new Exercise("Deska (Plank)", "Utrzymanie pozycji podporu na przedramionach", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),
                new Exercise("Uginanie ramion", "Uginanie ramion z hantlami stojąc", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.BEGINNER, 3.0, Equipment.BASIC),
                new Exercise("Bieg na bieżni", "Umiarkowany bieg w tempie 10 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 9.8, Equipment.GYM),
                new Exercise("Pajacyki", "Skoki rozkroczne z wymachem ramion", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 8.0, Equipment.NONE),
                new Exercise("Wyciskanie żołnierskie", "Wyciskanie hantli nad głowę siedząc", ExerciseCategory.STRENGTH, MuscleGroup.SHOULDERS, AdvancementLevel.INTERMEDIATE, 5.0, Equipment.BASIC)
        );
        return exerciseRepository.saveAll(exercises);
    }
}

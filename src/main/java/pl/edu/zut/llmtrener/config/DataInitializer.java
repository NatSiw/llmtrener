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
import java.time.DayOfWeek;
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
    private static final List<String> RICH_DATA_USERS = List.of("senna@ex.com", "silny@ex.com", "zwykla@ex.com", "pon@ex.com", "wypalony@ex.com");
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
        String[] goodFeedback = {"ez, mogłabym więcej", "petarda", "lekko poszło, dawaj więcej"};
        String[] badFeedback = {"umieram", "ledwo rzyję, wszystko boli", "za cienzko, nie dałeeeem rady"};
        String[] normalFeedback = {"spoko", "ok bylo", "średnio, ale dałem radę", "mam dosc"};

        for (User user : users) {
            String email = user.getEmail();
            int completedCount = RICH_DATA_USERS.contains(email) ? 8 : 3;

            for (int i = 0; i < completedCount + 2; i++) {
                WorkoutDay day;
                if (i < completedCount) {
                    LocalDate date = LocalDate.now().minusDays(1 + (completedCount - 1 - i) * 3);
                    int rpe;
                    if (email.equals("admin@example.com") || email.equals("silny@ex.com")) {
                        rpe = random.nextInt(3) + 2;
                    } else if (email.equals("adas@example.com")) {
                        rpe = random.nextInt(2) + 9;
                    } else if (email.equals("senna@ex.com")) {
                        rpe = 12 - sennaSleep(date);
                    } else if (email.equals("pon@ex.com")) {
                        rpe = date.getDayOfWeek() == DayOfWeek.MONDAY ? 9 : 4;
                    } else if (email.equals("wypalony@ex.com")) {
                        rpe = date.isAfter(LocalDate.now().minusDays(7)) ? 9 : 4;
                    } else {
                        rpe = random.nextInt(4) + 5;
                    }

                    String feedback;
                    if (rpe >= 8) {
                        feedback = badFeedback[random.nextInt(badFeedback.length)];
                    } else if (rpe <= 4) {
                        feedback = goodFeedback[random.nextInt(goodFeedback.length)];
                    } else {
                        feedback = normalFeedback[random.nextInt(normalFeedback.length)];
                    }
                    day = new WorkoutDay(user, date, "Trening " + (i + 1), WorkoutStatus.COMPLETED, rpe, feedback);
                } else {
                    day = new WorkoutDay(user, LocalDate.now().plusDays((i - completedCount + 1) * 2), "Trening " + (i + 1), WorkoutStatus.PLANNED, null, null);
                }

                int exerciseCount = random.nextInt(3) + 3;
                for (int j = 0; j < exerciseCount; j++) {
                    Exercise exercise = exercises.get(random.nextInt(exercises.size()));
                    if (exercise.getCategory() == ExerciseCategory.CARDIO) {
                        day.getExercises().add(new WorkoutExercise(day, exercise, 1, null, 0.0, 20));
                    } else {
                        day.getExercises().add(new WorkoutExercise(day, exercise, 3, 10, 0.0, null));
                    }
                }

                workoutDayRepository.save(day);
            }
        }
    }

    private void createHealthStatuses(List<User> users) {
        for (User user : users) {
            String email = user.getEmail();
            int healthDays = 10;
            if (RICH_DATA_USERS.contains(email)) {
                healthDays = 28;
            } else if (email.equals("nowa@ex.com")) {
                healthDays = 3;
            }

            for (int i = 0; i < healthDays; i++) {
                LocalDate date = LocalDate.now().minusDays(i);
                int wellbeing;
                int sleepQuality;
                int physicalExhaustion;
                if (email.equals("admin@example.com") || email.equals("silny@ex.com")) {
                    wellbeing = random.nextInt(2) + 9;
                    sleepQuality = random.nextInt(2) + 9;
                    physicalExhaustion = random.nextInt(2) + 1;
                } else if (email.equals("adas@example.com")) {
                    wellbeing = random.nextInt(2) + 2;
                    sleepQuality = random.nextInt(2) + 2;
                    physicalExhaustion = random.nextInt(2) + 9;
                } else if (email.equals("senna@ex.com")) {
                    wellbeing = random.nextInt(2) + 5;
                    sleepQuality = sennaSleep(date);
                    physicalExhaustion = random.nextInt(2) + 5;
                } else if (email.equals("pon@ex.com")) {
                    boolean monday = date.getDayOfWeek() == DayOfWeek.MONDAY;
                    wellbeing = monday ? 4 : 7;
                    sleepQuality = monday ? 2 : 8;
                    physicalExhaustion = monday ? 7 : 3;
                } else if (email.equals("wypalony@ex.com")) {
                    boolean lastWeek = date.isAfter(LocalDate.now().minusDays(7));
                    wellbeing = lastWeek ? 3 : 8;
                    sleepQuality = lastWeek ? 3 : 8;
                    physicalExhaustion = lastWeek ? 9 : 3;
                } else {
                    wellbeing = random.nextInt(5) + 4;
                    sleepQuality = random.nextInt(5) + 4;
                    physicalExhaustion = random.nextInt(5) + 3;
                }
                healthStatusRepository.save(new HealthStatus(user, date, wellbeing, sleepQuality, physicalExhaustion));
            }
        }
    }

    private int sennaSleep(LocalDate date) {
        return 2 + date.getDayOfMonth() % 5;
    }

    private List<User> createUsers() {
        List<User> users = List.of(
                new User(null, "Adam Kowalski", "adas@example.com", bCryptPasswordEncoder.encode("adampass"), Gender.MALE, LocalDate.of(1995, 5, 10), 180, 80.5, FitnessGoal.MUSCLE_GAIN, AdvancementLevel.BEGINNER, Role.USER),
                new User(null, "Ewa Nowak", "ewa@example.com", bCryptPasswordEncoder.encode("ewapass"), Gender.FEMALE, LocalDate.of(1998, 11, 20), 165, 58.0, FitnessGoal.FAT_LOSS, AdvancementLevel.BEGINNER, Role.USER),
                new User(null, "Tomasz Wiśniewski", "tomasz@example.com", bCryptPasswordEncoder.encode("tomaszpass"), Gender.MALE, LocalDate.of(1990, 2, 15), 185, 95.0, FitnessGoal.FAT_LOSS, AdvancementLevel.BEGINNER, Role.USER),
                new User(null, "Katarzyna Wójcik", "kasia@example.com", bCryptPasswordEncoder.encode("katarzynapass"), Gender.FEMALE, LocalDate.of(2001, 7, 8), 170, 65.0, FitnessGoal.GENERAL_FITNESS, AdvancementLevel.INTERMEDIATE, Role.USER),
                new User(null, "Michał Kamiński", "michal@example.com", bCryptPasswordEncoder.encode("michalpass"), Gender.MALE, LocalDate.of(1992, 12, 1), 178, 85.0, FitnessGoal.MUSCLE_GAIN, AdvancementLevel.ADVANCED, Role.USER),
                new User(null, "admin", "admin@example.com", bCryptPasswordEncoder.encode("admin1"), Gender.FEMALE, LocalDate.of(2002, 12, 7), 165, 75.0, FitnessGoal.GENERAL_FITNESS, AdvancementLevel.BEGINNER, Role.ADMIN),
                new User(null, "Sara Senna", "senna@ex.com", bCryptPasswordEncoder.encode("sennapass"), Gender.FEMALE, LocalDate.of(1999, 3, 14), 168, 62.0, FitnessGoal.FAT_LOSS, AdvancementLevel.BEGINNER, Role.USER),
                new User(null, "Szymon Silny", "silny@ex.com", bCryptPasswordEncoder.encode("silnypass"), Gender.MALE, LocalDate.of(1996, 8, 2), 183, 88.0, FitnessGoal.MUSCLE_GAIN, AdvancementLevel.ADVANCED, Role.USER),
                new User(null, "Zuza Zwykła", "zwykla@ex.com", bCryptPasswordEncoder.encode("zwyklapass"), Gender.FEMALE, LocalDate.of(2000, 1, 25), 166, 60.0, FitnessGoal.GENERAL_FITNESS, AdvancementLevel.INTERMEDIATE, Role.USER),
                new User(null, "Paweł Poniedziałek", "pon@ex.com", bCryptPasswordEncoder.encode("ponpass"), Gender.MALE, LocalDate.of(1994, 6, 30), 179, 77.0, FitnessGoal.ENDURANCE, AdvancementLevel.INTERMEDIATE, Role.USER),
                new User(null, "Wiktor Wypalony", "wypalony@ex.com", bCryptPasswordEncoder.encode("wypalonypass"), Gender.MALE, LocalDate.of(1991, 10, 11), 181, 84.0, FitnessGoal.STRENGTH, AdvancementLevel.INTERMEDIATE, Role.USER),
                new User(null, "Nina Nowa", "nowa@ex.com", bCryptPasswordEncoder.encode("nowapass"), Gender.FEMALE, LocalDate.of(2003, 4, 5), 162, 55.0, FitnessGoal.GENERAL_FITNESS, AdvancementLevel.BEGINNER, Role.USER)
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
                new Exercise("Wyciskanie żołnierskie", "Wyciskanie hantli nad głowę siedząc", ExerciseCategory.STRENGTH, MuscleGroup.SHOULDERS, AdvancementLevel.INTERMEDIATE, 5.0, Equipment.BASIC),
                new Exercise("Bieg zwykły", "Bieg truchtem", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 5.0, Equipment.NONE),
                new Exercise("Wykroki", "Wykroki naprzemienne w miejscu", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 4.0, Equipment.NONE),
                new Exercise("Mostek biodrowy", "Unoszenie bioder w leżeniu na plecach", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 3.5, Equipment.NONE),
                new Exercise("Brzuszki", "Spięcia brzucha w leżeniu na plecach", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),
                new Exercise("Szybki marsz", "Marsz w tempie ok. 6 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 4.3, Equipment.NONE),
                new Exercise("Rozciąganie", "Statyczne rozciąganie całego ciała", ExerciseCategory.FLEXIBILITY, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 2.3, Equipment.NONE),
                new Exercise("Wiosłowanie hantlem", "Przyciąganie hantla do biodra w opadzie tułowia", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.BEGINNER, 5.0, Equipment.BASIC),
                new Exercise("Przysiad z hantlem", "Przysiad z hantlem trzymanym przy klatce piersiowej", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 5.0, Equipment.BASIC),
                new Exercise("Rower stacjonarny", "Jazda na rowerze stacjonarnym w umiarkowanym tempie", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 6.8, Equipment.GYM),
                new Exercise("Burpees", "Przysiad, podpór, pompka i wyskok w jednym ruchu", ExerciseCategory.CALISTHENICS, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 8.0, Equipment.NONE),
                new Exercise("Skakanka", "Skakanie na skakance w umiarkowanym tempie", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 11.8, Equipment.BASIC),
                new Exercise("Przysiad ze sztangą", "Przysiad ze sztangą trzymaną na plecach", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 6.0, Equipment.GYM)
        );
        return exerciseRepository.saveAll(exercises);
    }
}

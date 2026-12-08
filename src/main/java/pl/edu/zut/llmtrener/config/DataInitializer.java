package pl.edu.zut.llmtrener.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.entities.enums.ExerciseCategory;
import pl.edu.zut.llmtrener.entities.enums.FitnessGoal;
import pl.edu.zut.llmtrener.entities.enums.Gender;
import pl.edu.zut.llmtrener.entities.enums.MuscleGroup;
import pl.edu.zut.llmtrener.entities.enums.Role;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;
import pl.edu.zut.llmtrener.repositories.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public DataInitializer(ExerciseRepository exerciseRepository, UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @Override
    public void run(String... args) {
        if (exerciseRepository.count() > 0 || userRepository.count() > 0) {
            return;
        }

        createExercises();
        createAdmin();
    }

    private void createAdmin() {
        userRepository.save(new User(null, "admin", "admin@example.com", bCryptPasswordEncoder.encode("admin1"), Gender.FEMALE, LocalDate.of(2002, 12, 7), 165, 75.0, FitnessGoal.GENERAL_FITNESS, AdvancementLevel.BEGINNER, Role.ADMIN));
    }

    private void createExercises() {
        List<Exercise> exercises = List.of(
                new Exercise("Pompki", "Pompki", "Klasyczne pompki w podporze przodem", ExerciseCategory.STRENGTH, MuscleGroup.CHEST, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),
                new Exercise("Pompki", "Pompki na kolanach", "Pompki z oparciem na kolanach", ExerciseCategory.STRENGTH, MuscleGroup.CHEST, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Pompki", "Pompki diamentowe", "Pompki z dłońmi blisko siebie pod klatką piersiową", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.INTERMEDIATE, 3.8, Equipment.NONE),
                new Exercise("Pompki", "Pompki na poręczach", "Opuszczanie i wypychanie ciała na poręczach", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.INTERMEDIATE, 3.8, Equipment.BASIC),

                new Exercise("Przysiady", "Przysiady z masą ciała", "Klasyczne przysiady", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),
                new Exercise("Przysiady", "Przysiad z hantlem", "Przysiad z hantlem trzymanym przy klatce piersiowej", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 5.0, Equipment.BASIC),
                new Exercise("Przysiady", "Przysiad sumo z hantlem", "Przysiad w szerokim rozkroku z hantlem trzymanym między nogami", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 5.0, Equipment.BASIC),
                new Exercise("Przysiady", "Przysiad ze sztangą", "Przysiad ze sztangą trzymaną na plecach", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 5.0, Equipment.GYM),
                new Exercise("Przysiady", "Wypychanie nogami na suwnicy", "Wypychanie platformy nogami na maszynie", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 3.5, Equipment.GYM),

                new Exercise("Wykroki", "Wykroki", "Wykroki naprzemienne w miejscu", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),
                new Exercise("Wykroki", "Wykroki z hantlami", "Wykroki naprzemienne z hantlami w dłoniach", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),
                new Exercise("Wykroki", "Przysiad bułgarski", "Przysiad na jednej nodze, druga oparta z tyłu na ławce", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 3.8, Equipment.NONE),
                new Exercise("Wykroki", "Wejścia na podwyższenie", "Wchodzenie jedną nogą na stopień", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),

                new Exercise("Pośladki", "Mostek biodrowy", "Unoszenie bioder w leżeniu na plecach", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Pośladki", "Hip thrust ze sztangą", "Unoszenie bioder ze sztangą, plecy oparte o ławkę", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 3.5, Equipment.GYM),
                new Exercise("Pośladki", "Odwodzenie nogi leżąc bokiem", "Unoszenie prostej nogi w górę w leżeniu na boku", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Pośladki", "Wykopy nogą w tył", "Wypychanie nogi w tył i w górę w klęku podpartym", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Pośladki", "Wspięcia na palce", "Unoszenie pięt i wspinanie się na palce stojąc", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),

                new Exercise("Martwy ciąg", "Martwy ciąg", "Podnoszenie sztangi z ziemi", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.ADVANCED, 5.0, Equipment.GYM),
                new Exercise("Martwy ciąg", "Martwy ciąg rumuński z hantlami", "Pochylanie tułowia z hantlami przy prawie prostych nogach", ExerciseCategory.STRENGTH, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 5.0, Equipment.BASIC),

                new Exercise("Klatka piersiowa", "Wyciskanie sztangi", "Wyciskanie sztangi leżąc na ławce płaskiej", ExerciseCategory.STRENGTH, MuscleGroup.CHEST, AdvancementLevel.INTERMEDIATE, 3.5, Equipment.GYM),
                new Exercise("Klatka piersiowa", "Wyciskanie hantli leżąc", "Wyciskanie hantli leżąc na ławce płaskiej", ExerciseCategory.STRENGTH, MuscleGroup.CHEST, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),
                new Exercise("Klatka piersiowa", "Rozpiętki z hantlami", "Rozkładanie i łączenie rąk z hantlami leżąc na ławce", ExerciseCategory.STRENGTH, MuscleGroup.CHEST, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),

                new Exercise("Plecy", "Podciąganie na drążku", "Podciąganie nachwytem", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.INTERMEDIATE, 3.8, Equipment.BASIC),
                new Exercise("Plecy", "Podciąganie australijskie", "Podciąganie klatki do nisko zawieszonego drążka, stopy na ziemi", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.BEGINNER, 3.8, Equipment.BASIC),
                new Exercise("Plecy", "Ściąganie drążka wyciągu", "Ściąganie drążka wyciągu górnego do klatki piersiowej", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.BEGINNER, 3.5, Equipment.GYM),
                new Exercise("Plecy", "Wiosłowanie na wyciągu siedząc", "Przyciąganie uchwytu wyciągu dolnego do brzucha", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.BEGINNER, 3.5, Equipment.GYM),
                new Exercise("Plecy", "Wiosłowanie hantlem", "Przyciąganie hantla do biodra w opadzie tułowia", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),
                new Exercise("Plecy", "Wiosłowanie sztangą", "Przyciąganie sztangi do brzucha w opadzie tułowia", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.INTERMEDIATE, 3.5, Equipment.GYM),
                new Exercise("Plecy", "Superman", "Unoszenie rąk i nóg w leżeniu na brzuchu", ExerciseCategory.STRENGTH, MuscleGroup.BACK, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),

                new Exercise("Barki", "Wyciskanie żołnierskie", "Wyciskanie hantli nad głowę siedząc", ExerciseCategory.STRENGTH, MuscleGroup.SHOULDERS, AdvancementLevel.INTERMEDIATE, 3.5, Equipment.BASIC),
                new Exercise("Barki", "Unoszenie hantli bokiem", "Unoszenie hantli bokiem do wysokości barków", ExerciseCategory.STRENGTH, MuscleGroup.SHOULDERS, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),
                new Exercise("Barki", "Unoszenie hantli przodem", "Unoszenie hantli przed sobą do wysokości barków", ExerciseCategory.STRENGTH, MuscleGroup.SHOULDERS, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),

                new Exercise("Ramiona", "Uginanie ramion", "Uginanie ramion z hantlami stojąc", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),
                new Exercise("Ramiona", "Uginanie młotkowe", "Uginanie ramion z hantlami trzymanymi pionowo", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),
                new Exercise("Ramiona", "Prostowanie ramion z hantlem", "Prostowanie ramion z hantlem trzymanym nad głową", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.BEGINNER, 3.5, Equipment.BASIC),
                new Exercise("Ramiona", "Prostowanie ramion na wyciągu", "Prostowanie ramion w dół z linką wyciągu górnego", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.BEGINNER, 3.5, Equipment.GYM),
                new Exercise("Ramiona", "Pompki w podporze tyłem", "Uginanie ramion z dłońmi opartymi z tyłu o krzesło lub ławkę", ExerciseCategory.STRENGTH, MuscleGroup.ARMS, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),

                new Exercise("Brzuch", "Brzuszki", "Spięcia brzucha w leżeniu na plecach", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Brzuch", "Deska (Plank)", "Utrzymanie pozycji podporu na przedramionach", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Brzuch", "Deska bokiem", "Utrzymanie podporu bokiem na jednym przedramieniu", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Brzuch", "Nożyce", "Naprzemienne krzyżowanie prostych nóg w leżeniu na plecach", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Brzuch", "Unoszenie nóg w leżeniu", "Unoszenie prostych nóg do pionu w leżeniu na plecach", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Brzuch", "Rowerek", "Naprzemienne przyciąganie łokcia do przeciwnego kolana w leżeniu", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),
                new Exercise("Brzuch", "Russian twist", "Skręty tułowia w siadzie z uniesionymi nogami", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.INTERMEDIATE, 2.8, Equipment.NONE),
                new Exercise("Brzuch", "Martwy robak", "Naprzemienne prostowanie ręki i przeciwnej nogi w leżeniu na plecach", ExerciseCategory.STRENGTH, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE),

                new Exercise("Trening kondycyjny", "Pajacyki", "Skoki rozkroczne z wymachem ramion", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 7.5, Equipment.NONE),
                new Exercise("Trening kondycyjny", "Burpees", "Przysiad, podpór, pompka i wyskok w jednym ruchu", ExerciseCategory.CALISTHENICS, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 7.5, Equipment.NONE),
                new Exercise("Trening kondycyjny", "Trening interwałowy (HIIT)", "Krótkie intensywne ćwiczenia na zmianę z przerwą", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 7.0, Equipment.NONE),
                new Exercise("Trening kondycyjny", "Skakanka", "Skakanie na skakance w umiarkowanym tempie", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 11.8, Equipment.BASIC),
                new Exercise("Trening kondycyjny", "Swing kettlebellem", "Wymach kettlebella sprzed bioder do wysokości klatki piersiowej", ExerciseCategory.STRENGTH, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 9.8, Equipment.BASIC),
                new Exercise("Trening kondycyjny", "Worek bokserski", "Uderzenia w worek bokserski w umiarkowanym tempie", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 7.0, Equipment.GYM),

                new Exercise("Spacer i marsz", "Spacer wolny", "Spokojny spacer, poniżej 3 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 2.3, Equipment.NONE),
                new Exercise("Spacer i marsz", "Spacer", "Spacer w zwykłym tempie, ok. 4,5-5,5 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 3.8, Equipment.NONE),
                new Exercise("Spacer i marsz", "Szybki marsz", "Marsz w tempie ok. 5,6-6,3 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 4.8, Equipment.NONE),
                new Exercise("Spacer i marsz", "Marsz pod górę", "Marsz pod górę lub na bieżni z nachyleniem 6-10%", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 7.0, Equipment.NONE),
                new Exercise("Spacer i marsz", "Nordic walking", "Marsz z kijami, ok. 5,8-7,1 km/h", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 5.3, Equipment.BASIC),
                new Exercise("Spacer i marsz", "Wędrówka górska", "Wędrówka po górach i bezdrożach", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 6.0, Equipment.NONE),
                new Exercise("Spacer i marsz", "Wchodzenie po schodach", "Wchodzenie po schodach w umiarkowanym tempie", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 6.8, Equipment.NONE),

                new Exercise("Bieg", "Marszobieg", "Bieg na zmianę z marszem", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 6.0, Equipment.NONE),
                new Exercise("Bieg", "Trucht", "Bardzo spokojny bieg, ok. 6,5 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 6.5, Equipment.NONE),
                new Exercise("Bieg", "Bieg", "Bieg w tempie ok. 10 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 9.3, Equipment.NONE),
                new Exercise("Bieg", "Bieg na bieżni", "Bieg na bieżni w tempie ok. 10 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 9.3, Equipment.GYM),
                new Exercise("Bieg", "Szybki bieg", "Bieg w tempie ok. 12 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.ADVANCED, 11.8, Equipment.NONE),
                new Exercise("Bieg", "Bieg w terenie", "Bieg po nierównym terenie, z podbiegami", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 9.3, Equipment.NONE),

                new Exercise("Rower", "Jazda na rowerze", "Spokojna jazda, ok. 16-19 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 6.8, Equipment.BASIC),
                new Exercise("Rower", "Szybka jazda na rowerze", "Jazda ok. 22-25 km/h", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 10.0, Equipment.BASIC),
                new Exercise("Rower", "Rower stacjonarny", "Jazda w umiarkowanym tempie, ok. 90-100 W", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.BEGINNER, 6.0, Equipment.GYM),
                new Exercise("Rower", "Spinning", "Zajęcia na rowerze stacjonarnym", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 9.0, Equipment.GYM),

                new Exercise("Maszyny cardio", "Orbitrek", "Trening na orbitreku w umiarkowanym tempie", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 5.0, Equipment.GYM),
                new Exercise("Maszyny cardio", "Wioślarz", "Wiosłowanie na ergometrze w umiarkowanym tempie", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 5.0, Equipment.GYM),
                new Exercise("Maszyny cardio", "Stepper", "Wchodzenie na maszynie schodowej", ExerciseCategory.CARDIO, MuscleGroup.LEGS, AdvancementLevel.INTERMEDIATE, 9.3, Equipment.GYM),

                new Exercise("Pływanie", "Pływanie rekreacyjne", "Spokojne pływanie dowolnym stylem", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 6.0, Equipment.GYM),
                new Exercise("Pływanie", "Pływanie kraulem", "Pływanie kraulem w średnim tempie", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 8.0, Equipment.GYM),

                new Exercise("Taniec i aerobik", "Aerobik", "Aerobik bez skoków, np. z nagraniem w domu", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 4.8, Equipment.NONE),
                new Exercise("Taniec i aerobik", "Zumba", "Zajęcia taneczne zumba", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 6.5, Equipment.NONE),
                new Exercise("Taniec i aerobik", "Taniec wolny", "Np. walc, fokstrot, wolny taniec", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 3.0, Equipment.NONE),
                new Exercise("Taniec i aerobik", "Taniec umiarkowany", "Np. salsa, swing, merengue, taniec brzucha", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 4.5, Equipment.NONE),
                new Exercise("Taniec i aerobik", "Taniec szybki", "Np. dyskoteka, taniec ludowy, polka", ExerciseCategory.CARDIO, MuscleGroup.FULL_BODY, AdvancementLevel.INTERMEDIATE, 9.8, Equipment.NONE),

                new Exercise("Rozciąganie i joga", "Rozciąganie", "Statyczne rozciąganie całego ciała", ExerciseCategory.FLEXIBILITY, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 2.3, Equipment.NONE),
                new Exercise("Rozciąganie i joga", "Joga", "Spokojna joga, np. hatha", ExerciseCategory.FLEXIBILITY, MuscleGroup.FULL_BODY, AdvancementLevel.BEGINNER, 2.3, Equipment.NONE),
                new Exercise("Rozciąganie i joga", "Pilates", "Ćwiczenia pilates na macie", ExerciseCategory.FLEXIBILITY, MuscleGroup.CORE, AdvancementLevel.BEGINNER, 2.8, Equipment.NONE)
        );
        exerciseRepository.saveAll(exercises);
    }
}

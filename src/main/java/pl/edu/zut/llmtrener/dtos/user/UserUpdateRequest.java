package pl.edu.zut.llmtrener.dtos.user;

import jakarta.validation.constraints.*;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.FitnessGoal;
import pl.edu.zut.llmtrener.entities.enums.Gender;

import java.time.LocalDate;

public record UserUpdateRequest(
        @NotBlank(message = "Nazwa nie może być pusta.")
        String name,

        @NotBlank(message = "E-mail nie może być pusty.")
        @Email(message = "Nieprawidłowy format e-maila.")
        String email,

        @NotNull(message = "Płeć nie może być pusta.")
        Gender gender,

        @NotNull(message = "Data urodzenia nie może być pusta.")
        @Past(message = "Data urodzenia musi być w przeszłości.")
        LocalDate birthDate,

        @NotNull(message = "Wzrost nie może być pusty.")
        @Positive(message = "Wzrost musi być większy od 0.")
        Integer height,

        @NotNull(message = "Waga nie może być pusta.")
        @Positive(message = "Waga musi być większa od 0.")
        Double weight,

        @NotNull(message = "Cel nie może być pusty.")
        FitnessGoal goal,

        @NotNull(message = "Poziom zaawansowania nie może być pusty.")
        AdvancementLevel advancementLevel
) {}

package pl.edu.zut.llmtrener.dtos.user;

import jakarta.validation.constraints.*;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.FitnessGoal;
import pl.edu.zut.llmtrener.entities.enums.Gender;

import java.time.LocalDate;
import java.time.Period;

public record UserCreateRequest(
        @NotBlank(message = "Nazwa nie może być pusta.")
        String name,

        @NotBlank(message = "E-mail nie może być pusty.")
        @Email(message = "Nieprawidłowy format e-maila.")
        String email,

        @NotBlank(message = "Hasło nie może być puste.")
        @Size(min = 6, message = "Hasło musi mieć co najmniej 6 znaków.")
        String password,

        @NotNull(message = "Płeć nie może być pusta.")
        Gender gender,

        @NotNull(message = "Data urodzenia nie może być pusta.")
        LocalDate birthDate,

        @NotNull(message = "Wzrost nie może być pusty.")
        @Min(value = 90, message = "Wzrost musi być od 90 do 250 cm.")
        @Max(value = 250, message = "Wzrost musi być od 90 do 250 cm.")
        Integer height,

        @NotNull(message = "Waga nie może być pusta.")
        @Min(value = 30, message = "Waga musi być od 30 do 300 kg.")
        @Max(value = 300, message = "Waga musi być od 30 do 300 kg.")
        Double weight,

        @NotNull(message = "Cel nie może być pusty.")
        FitnessGoal goal,

        @NotNull(message = "Poziom zaawansowania nie może być pusty.")
        AdvancementLevel advancementLevel
) {
    @AssertTrue(message = "Wiek musi być od 18 do 100 lat.")
    public boolean isAgeInRange() {
        if (birthDate == null) {
            return true;
        }
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        return age >= 18 && age <= 100;
    }
}

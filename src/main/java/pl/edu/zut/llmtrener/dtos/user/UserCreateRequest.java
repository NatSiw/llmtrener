package pl.edu.zut.llmtrener.dtos.user;

import jakarta.validation.constraints.*;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.FitnessGoal;
import pl.edu.zut.llmtrener.entities.enums.Gender;

import java.time.LocalDate;

public record UserCreateRequest(
        @NotBlank(message = "Name cannot be blank")
        String name,

        @NotBlank(message = "Email cannot be blank")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password cannot be blank")
        @Size(min = 6, message = "Password must be at least 6 characters")
        String password,

        @NotNull(message = "Gender cannot be null")
        Gender gender,

        @NotNull(message = "Birth date cannot be null")
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate,

        @NotNull(message = "Height cannot be null")
        @Positive(message = "Height must be greater than 0")
        Integer height,

        @NotNull(message = "Weight cannot be null")
        @Positive(message = "Weight must be greater than 0")
        Double weight,

        @NotNull(message = "Goal cannot be null")
        FitnessGoal goal,

        @NotNull(message = "Advancement level cannot be null")
        AdvancementLevel advancementLevel
) {}

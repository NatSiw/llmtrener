package pl.edu.zut.llmtrener.dtos.workoutexercise;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record WorkoutExerciseCreateRequest(
        @NotNull(message = "Id ćwiczenia nie może być puste.")
        Long exerciseId,

        @NotNull(message = "Liczba serii nie może być pusta.")
        @Positive(message = "Liczba serii musi być większa od 0.")
        Integer sets,

        @Positive(message = "Liczba powtórzeń musi być większa od 0.")
        Integer reps,

        @PositiveOrZero(message = "Ciężar nie może być ujemny.")
        Double weightKg,

        @Positive(message = "Liczba minut musi być większa od 0.")
        Integer durationMinutes
) {}

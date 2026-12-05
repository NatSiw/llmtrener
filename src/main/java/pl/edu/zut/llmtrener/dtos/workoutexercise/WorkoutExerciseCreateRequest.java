package pl.edu.zut.llmtrener.dtos.workoutexercise;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record WorkoutExerciseCreateRequest(
        @NotNull(message = "Id ćwiczenia nie może być puste.")
        Long exerciseId,

        @NotNull(message = "Liczba serii nie może być pusta.")
        @Min(value = 1, message = "Liczba serii musi być od 1 do 20.")
        @Max(value = 20, message = "Liczba serii musi być od 1 do 20.")
        Integer sets,

        @Min(value = 1, message = "Liczba powtórzeń musi być od 1 do 200.")
        @Max(value = 200, message = "Liczba powtórzeń musi być od 1 do 200.")
        Integer reps,

        @PositiveOrZero(message = "Ciężar musi być od 0 do 500 kg.")
        @Max(value = 500, message = "Ciężar musi być od 0 do 500 kg.")
        Double weightKg,

        @Min(value = 1, message = "Liczba minut musi być od 1 do 360.")
        @Max(value = 360, message = "Liczba minut musi być od 1 do 360.")
        Integer durationMinutes
) {}

package pl.edu.zut.llmtrener.dtos.workoutexercise;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record WorkoutExerciseCreateRequest(
        @NotNull(message = "Exercise ID cannot be null")
        Long exerciseId,

        @NotNull(message = "Sets cannot be null")
        @Positive(message = "Sets must be greater than 0")
        Integer sets,

        @Positive(message = "Reps must be greater than 0")
        Integer reps,

        @PositiveOrZero(message = "Weight must be positive or zero")
        Double weightKg,

        @Positive(message = "Duration must be greater than 0")
        Integer durationMinutes
) {}

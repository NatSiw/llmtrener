package pl.edu.zut.llmtrener.dtos.workoutday;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pl.edu.zut.llmtrener.dtos.workoutexercise.WorkoutExerciseCreateRequest;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;

import java.time.LocalDate;
import java.util.List;

public record WorkoutDayCreateRequest(
        @NotNull(message = "User ID cannot be null")
        Long userId,

        @NotNull(message = "Date cannot be null")
        LocalDate date,

        @NotBlank(message = "Name cannot be blank")
        String name,

        WorkoutStatus status,

        @Min(value = 1, message = "RPE must be between 1 and 10")
        @Max(value = 10, message = "RPE must be between 1 and 10")
        Integer rpe,

        String userFeedback,

        @Valid
        List<WorkoutExerciseCreateRequest> exercises
) {}

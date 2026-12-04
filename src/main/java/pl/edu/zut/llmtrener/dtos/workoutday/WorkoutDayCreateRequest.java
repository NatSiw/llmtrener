package pl.edu.zut.llmtrener.dtos.workoutday;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.edu.zut.llmtrener.dtos.workoutexercise.WorkoutExerciseCreateRequest;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;

import java.time.LocalDate;
import java.util.List;

public record WorkoutDayCreateRequest(
        @NotNull(message = "Id użytkownika nie może być puste.")
        Long userId,

        @NotNull(message = "Data nie może być pusta.")
        LocalDate date,

        @NotBlank(message = "Nazwa nie może być pusta.")
        String name,

        WorkoutStatus status,

        @Min(value = 1, message = "RPE musi być od 1 do 10.")
        @Max(value = 10, message = "RPE musi być od 1 do 10.")
        Integer rpe,

        @Size(max = 255, message = "Komentarz może mieć najwyżej 255 znaków.")
        String userFeedback,

        @NotEmpty(message = "Trening musi mieć co najmniej jedno ćwiczenie.")
        @Valid
        List<WorkoutExerciseCreateRequest> exercises
) {}

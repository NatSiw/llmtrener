package pl.edu.zut.llmtrener.dtos.llm;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.entities.enums.LlmModel;

public record PlanUsersPreferencesRequest(
        @NotNull(message = "Liczba dni nie może być pusta.")
        @Min(value = 1, message = "Liczba dni musi być od 1 do 84.")
        @Max(value = 84, message = "Liczba dni musi być od 1 do 84.")
        Integer days,

        @NotNull(message = "Liczba treningów w tygodniu nie może być pusta.")
        @Min(value = 1, message = "Liczba treningów w tygodniu musi być od 1 do 7.")
        @Max(value = 7, message = "Liczba treningów w tygodniu musi być od 1 do 7.")
        Integer workoutsPerWeek,

        @NotNull(message = "Czas treningu nie może być pusty.")
        @Min(value = 10, message = "Czas treningu musi być od 10 do 360 minut.")
        @Max(value = 360, message = "Czas treningu musi być od 10 do 360 minut.")
        Integer minutesPerWorkout,

        @NotNull(message = "Sprzęt nie może być pusty.")
        Equipment equipment,

        @NotNull(message = "Model nie może być pusty.")
        LlmModel model,

        @Size(max = 500, message = "Komentarz może mieć najwyżej 500 znaków.")
        String comment,

        boolean replaceCurrentPlan

) {}

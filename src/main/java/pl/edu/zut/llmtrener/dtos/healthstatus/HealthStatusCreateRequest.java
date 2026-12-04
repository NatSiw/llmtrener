package pl.edu.zut.llmtrener.dtos.healthstatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record HealthStatusCreateRequest(
        @NotNull(message = "Id użytkownika nie może być puste.")
        Long userId,

        @NotNull(message = "Data nie może być pusta.")
        @PastOrPresent(message = "Data wpisu zdrowia nie może być w przyszłości.")
        LocalDate date,

        @NotNull(message = "Samopoczucie nie może być puste.")
        @Min(value = 1, message = "Samopoczucie musi być od 1 do 10.")
        @Max(value = 10, message = "Samopoczucie musi być od 1 do 10.")
        Integer wellbeing,

        @NotNull(message = "Jakość snu nie może być pusta.")
        @Min(value = 1, message = "Jakość snu musi być od 1 do 10.")
        @Max(value = 10, message = "Jakość snu musi być od 1 do 10.")
        Integer sleepQuality,

        @NotNull(message = "Zmęczenie nie może być puste.")
        @Min(value = 1, message = "Zmęczenie musi być od 1 do 10.")
        @Max(value = 10, message = "Zmęczenie musi być od 1 do 10.")
        Integer physicalExhaustion
) {}

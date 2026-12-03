package pl.edu.zut.llmtrener.dtos.healthstatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record HealthStatusCreateRequest(
        @NotNull(message = "User ID cannot be null")
        Long userId,

        @NotNull(message = "Date cannot be null")
        @PastOrPresent(message = "Health status date cannot be in the future")
        LocalDate date,

        @NotNull(message = "Wellbeing cannot be null")
        @Min(value = 1, message = "Wellbeing must be between 1 and 10")
        @Max(value = 10, message = "Wellbeing must be between 1 and 10")
        Integer wellbeing,

        @NotNull(message = "Sleep quality cannot be null")
        @Min(value = 1, message = "Sleep quality must be between 1 and 10")
        @Max(value = 10, message = "Sleep quality must be between 1 and 10")
        Integer sleepQuality,

        @NotNull(message = "Physical exhaustion cannot be null")
        @Min(value = 1, message = "Physical exhaustion must be between 1 and 10")
        @Max(value = 10, message = "Physical exhaustion must be between 1 and 10")
        Integer physicalExhaustion
) {}

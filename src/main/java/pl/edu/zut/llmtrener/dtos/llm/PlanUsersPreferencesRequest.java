package pl.edu.zut.llmtrener.dtos.llm;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.edu.zut.llmtrener.entities.enums.Equipment;

public record PlanUsersPreferencesRequest(
        @NotNull(message = "Days cannot be null")
        @Min(value = 1, message = "Days must be between 1 and 28")
        @Max(value = 28, message = "Days must be between 1 and 28")
        Integer days,

        @NotNull(message = "Workouts per week cannot be null")
        @Min(value = 1, message = "Workouts per week must be between 1 and 7")
        @Max(value = 7, message = "Workouts per week must be between 1 and 7")
        Integer workoutsPerWeek,

        @NotNull(message = "Minutes per workout cannot be null")
        @Min(value = 10, message = "Minutes per workout must be between 10 and 360")
        @Max(value = 360, message = "Minutes per workout must be between 10 and 360")
        Integer minutesPerWorkout,

        @NotNull(message = "Equipment cannot be null")
        Equipment equipment,

        @Size(max = 500, message = "Comment cannot be longer than 500 characters")
        String comment,

        boolean replaceCurrentPlan

) {}

package pl.edu.zut.llmtrener.dtos.exercise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.entities.enums.ExerciseCategory;
import pl.edu.zut.llmtrener.entities.enums.MuscleGroup;

public record ExerciseUpdateRequest(
        @NotBlank(message = "Name cannot be blank")
        String name,

        String description,

        @NotNull(message = "Category cannot be null")
        ExerciseCategory category,

        @NotNull(message = "Muscle group cannot be null")
        MuscleGroup muscleGroup,

        @NotNull(message = "Advancement level cannot be null")
        AdvancementLevel advancementLevel,

        @NotNull(message = "MET cannot be null")
        @Positive(message = "MET must be greater than 0")
        Double met,

        @NotNull(message = "Equipment cannot be null")
        Equipment equipment
) {}

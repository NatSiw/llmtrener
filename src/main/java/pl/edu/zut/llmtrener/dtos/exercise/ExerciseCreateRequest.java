package pl.edu.zut.llmtrener.dtos.exercise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.entities.enums.ExerciseCategory;
import pl.edu.zut.llmtrener.entities.enums.MuscleGroup;

public record ExerciseCreateRequest(
        @NotBlank(message = "Rodzaj nie może być pusty.")
        String type,

        @NotBlank(message = "Nazwa nie może być pusta.")
        String name,

        String description,

        @NotNull(message = "Kategoria nie może być pusta.")
        ExerciseCategory category,

        @NotNull(message = "Partia mięśni nie może być pusta.")
        MuscleGroup muscleGroup,

        @NotNull(message = "Poziom zaawansowania nie może być pusty.")
        AdvancementLevel advancementLevel,

        @NotNull(message = "MET nie może być pusty.")
        @Positive(message = "MET musi być większy od 0.")
        Double met,

        @NotNull(message = "Sprzęt nie może być pusty.")
        Equipment equipment
) {}

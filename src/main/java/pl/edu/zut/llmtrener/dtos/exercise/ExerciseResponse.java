package pl.edu.zut.llmtrener.dtos.exercise;

import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.entities.enums.ExerciseCategory;
import pl.edu.zut.llmtrener.entities.enums.MuscleGroup;

public record ExerciseResponse(
        Long id,
        String type,
        String name,
        String description,
        ExerciseCategory category,
        MuscleGroup muscleGroup,
        AdvancementLevel advancementLevel,
        Double met,
        Equipment equipment
) {
    public static ExerciseResponse fromEntity(Exercise exercise) {
        return new ExerciseResponse(
                exercise.getId(),
                exercise.getType(),
                exercise.getName(),
                exercise.getDescription(),
                exercise.getCategory(),
                exercise.getMuscleGroup(),
                exercise.getAdvancementLevel(),
                exercise.getMet(),
                exercise.getEquipment()
        );
    }
}

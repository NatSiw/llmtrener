package pl.edu.zut.llmtrener.dtos.workoutexercise;

import pl.edu.zut.llmtrener.entities.WorkoutExercise;

public record WorkoutExerciseResponse(
        Long id,
        Long exerciseId,
        String exerciseName,
        Integer sets,
        Integer reps,
        Double weightKg,
        Integer durationMinutes
) {
    public static WorkoutExerciseResponse fromEntity(WorkoutExercise workoutExercise) {
        return new WorkoutExerciseResponse(
                workoutExercise.getId(),
                workoutExercise.getExercise() != null ? workoutExercise.getExercise().getId() : null,
                workoutExercise.getExercise() != null ? workoutExercise.getExercise().getName() : null,
                workoutExercise.getSets(),
                workoutExercise.getReps(),
                workoutExercise.getWeightKg(),
                workoutExercise.getDurationMinutes()
        );
    }
}

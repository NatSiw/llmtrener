package pl.edu.zut.llmtrener.dtos.workoutday;

import pl.edu.zut.llmtrener.dtos.workoutexercise.WorkoutExerciseResponse;
import pl.edu.zut.llmtrener.entities.WorkoutDay;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;

import java.time.LocalDate;
import java.util.List;

public record WorkoutDayResponse(
        Long id,
        Long userId,
        LocalDate date,
        String name,
        WorkoutStatus status,
        Integer rpe,
        String userFeedback,
        List<WorkoutExerciseResponse> exercises,
        long estimatedKcal
) {
    public static WorkoutDayResponse fromEntity(WorkoutDay workoutDay) {
        return new WorkoutDayResponse(
                workoutDay.getId(),
                workoutDay.getUser() != null ? workoutDay.getUser().getId() : null,
                workoutDay.getDate(),
                workoutDay.getName(),
                workoutDay.getStatus(),
                workoutDay.getRpe(),
                workoutDay.getUserFeedback(),
                workoutDay.getExercises() != null
                        ? workoutDay.getExercises().stream().map(WorkoutExerciseResponse::fromEntity).toList()
                        : List.of(),
                workoutDay.getEstimatedKcal()
        );
    }
}

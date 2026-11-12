package pl.edu.zut.llmtrener.dtos.workoutday;

public record WorkoutSummaryResponse(
        int completedWorkouts,
        int skippedWorkouts,
        long burnedKcal,
        Double averageRpe
) {}

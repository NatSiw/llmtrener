package pl.edu.zut.llmtrener.dtos.llm;

public record Averages(
        Double avgWellbeing,
        Double avgSleepQuality,
        Double avgPhysicalExhaustion,
        int healthEntries,
        Double avgRpe,
        int rpeEntries,
        int completedWorkouts,
        int skippedWorkouts
) {}
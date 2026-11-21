package pl.edu.zut.llmtrener.dtos.llm;

import java.time.DayOfWeek;
import java.util.Map;

public record PlanStatistics(
        Map<DayOfWeek, Averages> byDayOfWeek,
        Averages last7Days,
        Averages earlierDays,

        Double wellbeingRpeCorrelation,
        Double sleepRpeCorrelation,
        Double exhaustionRpeCorrelation,

        int healthRpePairs,
        int completedWorkouts,
        int skippedWorkouts
) {}
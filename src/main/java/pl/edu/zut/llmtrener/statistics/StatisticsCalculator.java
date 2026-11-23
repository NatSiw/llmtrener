package pl.edu.zut.llmtrener.statistics;

import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.llm.Averages;
import pl.edu.zut.llmtrener.dtos.llm.PlanStatistics;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StatisticsCalculator {

    public static PlanStatistics calculate(List<HealthStatusResponse> statuses, List<WorkoutDayResponse> workouts) {
        LocalDate weekAgo = LocalDate.now().minusDays(7);

        List<HealthStatusResponse> last7DaysStatuses = statuses.stream()
                .filter(status -> status.date().isAfter(weekAgo))
                .toList();
        List<HealthStatusResponse> earlierStatuses = statuses.stream()
                .filter(status -> !status.date().isAfter(weekAgo))
                .toList();
        List<WorkoutDayResponse> last7DaysWorkouts = workouts.stream()
                .filter(workout -> workout.date().isAfter(weekAgo))
                .toList();
        List<WorkoutDayResponse> earlierWorkouts = workouts.stream()
                .filter(workout -> !workout.date().isAfter(weekAgo))
                .toList();

        List<HealthRpePair> pairs = findHealthRpePairs(statuses, workouts);
        List<Integer> wellbeings = pairs.stream().map(HealthRpePair::wellbeing).toList();
        List<Integer> sleeps = pairs.stream().map(HealthRpePair::sleepQuality).toList();
        List<Integer> exhaustions = pairs.stream().map(HealthRpePair::physicalExhaustion).toList();
        List<Integer> rpes = pairs.stream().map(HealthRpePair::rpe).toList();

        Averages allDays = calculateAverages(statuses, workouts);

        return new PlanStatistics(
                calculateAveragesByDayOfWeek(statuses, workouts),
                calculateAverages(last7DaysStatuses, last7DaysWorkouts),
                calculateAverages(earlierStatuses, earlierWorkouts),
                calculateCorrelation(wellbeings, rpes),
                calculateCorrelation(sleeps, rpes),
                calculateCorrelation(exhaustions, rpes),
                pairs.size(),
                allDays.completedWorkouts(),
                allDays.skippedWorkouts()
        );
    }

    private static Averages calculateAverages(List<HealthStatusResponse> statuses, List<WorkoutDayResponse> workouts) {
        double wellbeingSum = 0;
        double sleepSum = 0;
        double exhaustionSum = 0;
        double rpeSum = 0;
        int rpeEntries = 0;
        int completedWorkouts = 0;
        int skippedWorkouts = 0;

        for (WorkoutDayResponse workout : workouts) {
            if (workout.status() == WorkoutStatus.COMPLETED) {
                completedWorkouts++;
                if (workout.rpe() != null) {
                    rpeSum += workout.rpe();
                    rpeEntries++;
                }
            } else if (workout.status() == WorkoutStatus.SKIPPED) {
                skippedWorkouts++;
            }
        }

        for (HealthStatusResponse status : statuses) {
            wellbeingSum += status.wellbeing();
            sleepSum += status.sleepQuality();
            exhaustionSum += status.physicalExhaustion();
        }
        int healthEntries = statuses.size();

        return new Averages(
            healthEntries > 0 ? round(wellbeingSum / healthEntries) : null,
            healthEntries > 0 ? round(sleepSum / healthEntries) : null,
            healthEntries > 0 ? round(exhaustionSum / healthEntries) : null,
            healthEntries,
            rpeEntries > 0 ? round(rpeSum / rpeEntries) : null,
            rpeEntries,
            completedWorkouts,
            skippedWorkouts
        );
    }

    private static Map<DayOfWeek, Averages> calculateAveragesByDayOfWeek(List<HealthStatusResponse> statuses, List<WorkoutDayResponse> workouts) {
        Map<DayOfWeek, Averages> result = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            List<HealthStatusResponse> dayStatuses = statuses.stream()
                    .filter(status -> status.date().getDayOfWeek() == day)
                    .toList();
            List<WorkoutDayResponse> dayWorkouts = workouts.stream()
                    .filter(workout -> workout.date().getDayOfWeek() == day)
                    .toList();
            result.put(day, calculateAverages(dayStatuses, dayWorkouts));
        }
        return result;
    }

    private record HealthRpePair(int wellbeing, int sleepQuality, int physicalExhaustion, int rpe) {}

    private static List<HealthRpePair> findHealthRpePairs(List<HealthStatusResponse> statuses, List<WorkoutDayResponse> workouts) {
        List<HealthRpePair> pairs = new ArrayList<>();
        for (WorkoutDayResponse workout : workouts) {
            if (workout.status() != WorkoutStatus.COMPLETED || workout.rpe() == null) {
                continue;
            }
            HealthStatusResponse status = findStatusForDate(statuses, workout.date());
            if (status == null) {
                status = findStatusForDate(statuses, workout.date().minusDays(1));
            }
            if (status != null) {
                pairs.add(new HealthRpePair(status.wellbeing(), status.sleepQuality(), status.physicalExhaustion(), workout.rpe()));
            }
        }
        return pairs;
    }

    private static HealthStatusResponse findStatusForDate(List<HealthStatusResponse> statuses, LocalDate date) {
        for (HealthStatusResponse status : statuses) {
            if (status.date().equals(date)) {
                return status;
            }
        }
        return null;
    }

    private static Double calculateCorrelation(List<Integer> x, List<Integer> y) {
        int n = x.size();
        if (n < 2) {
            return null;
        }

        double xMean = 0;
        double yMean = 0;
        for (int i = 0; i < n; i++) {
            xMean += x.get(i);
            yMean += y.get(i);
        }
        xMean = xMean / n;
        yMean = yMean / n;

        double covariance = 0;
        double xVariance = 0;
        double yVariance = 0;
        for (int i = 0; i < n; i++) {
            double xDiff = x.get(i) - xMean;
            double yDiff = y.get(i) - yMean;
            covariance += xDiff * yDiff;
            xVariance += xDiff * xDiff;
            yVariance += yDiff * yDiff;
        }

        if (xVariance == 0 || yVariance == 0) {
            return null;
        }
        return round(covariance / Math.sqrt(xVariance * yVariance));
    }

    public static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}

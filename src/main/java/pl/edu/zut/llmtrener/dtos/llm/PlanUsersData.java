package pl.edu.zut.llmtrener.dtos.llm;

import pl.edu.zut.llmtrener.dtos.exercise.ExerciseResponse;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.FitnessGoal;
import pl.edu.zut.llmtrener.entities.enums.Gender;

import java.util.List;

public record PlanUsersData(
        Gender gender,
        Integer age,
        Integer height,
        Double weight,
        FitnessGoal goal,
        AdvancementLevel advancementLevel,
        List<WorkoutDayResponse> recentWorkouts,
        List<HealthStatusResponse> recentHealthStatuses,
        List<ExerciseResponse> availableExercises,
        PlanStatistics statistics
) {
}

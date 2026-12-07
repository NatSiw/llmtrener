package pl.edu.zut.llmtrener.dtos.llm;

import pl.edu.zut.llmtrener.dtos.workoutday.MyWorkoutDayCreateRequest;

import java.util.List;

public record FilteredPlanResponse(List<String> analysis, String message, List<MyWorkoutDayCreateRequest> workoutDays, List<String> removedExercises) {
}

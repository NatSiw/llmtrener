package pl.edu.zut.llmtrener.exceptions;

public class WorkoutDayNotFoundException extends RuntimeException {
    public WorkoutDayNotFoundException(Long id) {
        super("Workout day with id " + id + " not found");
    }
}

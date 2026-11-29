package pl.edu.zut.llmtrener.exceptions;

import java.time.LocalDate;

public class WorkoutDayAlreadyExistsException extends RuntimeException {
    public WorkoutDayAlreadyExistsException(LocalDate date) {
        super("Workout for date " + date + " already exists");
    }
}

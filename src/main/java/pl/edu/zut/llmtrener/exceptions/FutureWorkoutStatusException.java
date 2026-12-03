package pl.edu.zut.llmtrener.exceptions;

import java.time.LocalDate;

public class FutureWorkoutStatusException extends RuntimeException {
    public FutureWorkoutStatusException(LocalDate date) {
        super("Workout on " + date + " is in the future, it needs to be PLANNED without RPE and feedback");
    }
}

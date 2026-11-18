package pl.edu.zut.llmtrener.exceptions;

import java.time.LocalDate;

public class PlanDateConflictException extends RuntimeException {
    public PlanDateConflictException(LocalDate date, LocalDate planStartDate) {
        super("Cannot plan a workout on " + date + ": new plan can start on " + planStartDate + " at the earliest");
    }
}

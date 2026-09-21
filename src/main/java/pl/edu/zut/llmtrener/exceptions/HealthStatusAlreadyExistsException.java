package pl.edu.zut.llmtrener.exceptions;

import java.time.LocalDate;

public class HealthStatusAlreadyExistsException extends RuntimeException {
    public HealthStatusAlreadyExistsException(LocalDate date) {
        super("Health status for date " + date + " already exists. Use update instead.");
    }
}

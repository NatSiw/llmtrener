package pl.edu.zut.llmtrener.exceptions;

import java.time.LocalDate;

public class HealthStatusAlreadyExistsException extends RuntimeException {
    public HealthStatusAlreadyExistsException(LocalDate date) {
        super("Wpis zdrowia dla dnia " + date + " już istnieje.");
    }
}

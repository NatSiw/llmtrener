package pl.edu.zut.llmtrener.exceptions;

public class HealthStatusNotFoundException extends RuntimeException {
    public HealthStatusNotFoundException(Long id) {
        super("Wpis zdrowia o id " + id + " nie istnieje.");
    }
}

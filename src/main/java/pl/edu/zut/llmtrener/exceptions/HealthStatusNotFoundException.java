package pl.edu.zut.llmtrener.exceptions;

public class HealthStatusNotFoundException extends RuntimeException {
    public HealthStatusNotFoundException(Long id) {
        super("Health status with id " + id + " not found");
    }
}

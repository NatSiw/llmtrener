package pl.edu.zut.llmtrener.exceptions;

public class WorkoutDayNotFoundException extends RuntimeException {
    public WorkoutDayNotFoundException(Long id) {
        super("Trening o id " + id + " nie istnieje.");
    }
}

package pl.edu.zut.llmtrener.exceptions;

public class ExerciseNotFoundException extends RuntimeException {
    public ExerciseNotFoundException(Long id) {
        super("Ćwiczenie o id " + id + " nie istnieje.");
    }
}

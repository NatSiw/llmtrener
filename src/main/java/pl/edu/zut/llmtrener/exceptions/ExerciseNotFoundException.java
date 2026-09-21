package pl.edu.zut.llmtrener.exceptions;

public class ExerciseNotFoundException extends RuntimeException {
    public ExerciseNotFoundException(Long id) {
        super("Exercise with id " + id + " not found");
    }
}

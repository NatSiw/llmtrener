package pl.edu.zut.llmtrener.exceptions;

public class ExerciseAlreadyExistsException extends RuntimeException {
    public ExerciseAlreadyExistsException(String name) {
        super("Exercise with name " + name + " already exists");
    }
}

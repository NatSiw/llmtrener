package pl.edu.zut.llmtrener.exceptions;

public class ExerciseAlreadyExistsException extends RuntimeException {
    public ExerciseAlreadyExistsException(String name) {
        super("Ćwiczenie o nazwie " + name + " już istnieje.");
    }
}

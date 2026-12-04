package pl.edu.zut.llmtrener.exceptions;

public class InvalidWorkoutExerciseException extends RuntimeException {
    public InvalidWorkoutExerciseException(String exerciseName) {
        super("Ćwiczenie '" + exerciseName + "' musi mieć powtórzenia albo czas w minutach.");
    }
}

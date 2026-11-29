package pl.edu.zut.llmtrener.exceptions;

public class InvalidWorkoutExerciseException extends RuntimeException {
    public InvalidWorkoutExerciseException(String exerciseName) {
        super("Exercise '" + exerciseName + "' must have either reps or duration");
    }
}

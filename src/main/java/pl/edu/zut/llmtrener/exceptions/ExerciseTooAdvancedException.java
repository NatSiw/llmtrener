package pl.edu.zut.llmtrener.exceptions;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;

public class ExerciseTooAdvancedException extends RuntimeException {
    public ExerciseTooAdvancedException(String exerciseName, AdvancementLevel userLevel) {
        super("Ćwiczenie '" + exerciseName + "' jest zbyt zaawansowane dla poziomu " + userLevel + ".");
    }
}
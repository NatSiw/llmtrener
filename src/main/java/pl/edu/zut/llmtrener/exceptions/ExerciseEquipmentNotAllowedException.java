package pl.edu.zut.llmtrener.exceptions;
import pl.edu.zut.llmtrener.entities.enums.Equipment;

public class ExerciseEquipmentNotAllowedException extends RuntimeException {
    public ExerciseEquipmentNotAllowedException(String exerciseName, Equipment equipment) {
        super("Ćwiczenie '" + exerciseName + "' wymaga sprzętu, który nie jest dostępny przy wyborze " + equipment + ".");
    }
}

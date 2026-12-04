package pl.edu.zut.llmtrener.exceptions;

import java.time.LocalDate;

public class FutureWorkoutStatusException extends RuntimeException {
    public FutureWorkoutStatusException(LocalDate date) {
        super("Trening z dnia " + date + " jest w przyszłości, może być tylko zaplanowany, bez RPE i komentarza.");
    }
}

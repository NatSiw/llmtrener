package pl.edu.zut.llmtrener.exceptions;

import java.time.LocalDate;

public class PlanDateConflictException extends RuntimeException {
    public PlanDateConflictException(LocalDate date, LocalDate planStartDate) {
        super("Nie można zaplanować treningu w dniu " + date + ": nowy plan może zacząć się najwcześniej " + planStartDate + ".");
    }
}

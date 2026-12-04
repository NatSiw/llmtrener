package pl.edu.zut.llmtrener.exceptions;

public class WrongCredentialsException extends RuntimeException {
    public WrongCredentialsException() {
        super("Zły e-mail lub hasło.");
    }
}

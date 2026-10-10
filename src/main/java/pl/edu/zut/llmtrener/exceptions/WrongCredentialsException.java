package pl.edu.zut.llmtrener.exceptions;

public class WrongCredentialsException extends RuntimeException {
    public WrongCredentialsException() {
        super("Wrong email or password");
    }
}

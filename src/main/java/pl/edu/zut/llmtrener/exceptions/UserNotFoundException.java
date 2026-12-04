package pl.edu.zut.llmtrener.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super("Użytkownik o id " + id + " nie istnieje.");
    }
}

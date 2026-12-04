package pl.edu.zut.llmtrener.dtos.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "E-mail nie może być pusty.")
        @Email(message = "Nieprawidłowy format e-maila.")
        String email,

        @NotBlank(message = "Hasło nie może być puste.")
        String password
) {}

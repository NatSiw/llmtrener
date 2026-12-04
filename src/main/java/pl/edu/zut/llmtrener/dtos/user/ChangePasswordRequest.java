package pl.edu.zut.llmtrener.dtos.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Obecne hasło nie może być puste.")
        String currentPassword,

        @NotBlank(message = "Nowe hasło nie może być puste.")
        @Size(min = 6, message = "Nowe hasło musi mieć co najmniej 6 znaków.")
        String newPassword
) {}

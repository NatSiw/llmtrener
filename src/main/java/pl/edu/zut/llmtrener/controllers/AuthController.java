package pl.edu.zut.llmtrener.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.zut.llmtrener.dtos.user.LoginRequest;
import pl.edu.zut.llmtrener.dtos.user.UserResponse;
import pl.edu.zut.llmtrener.services.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request, HttpSession session, HttpServletRequest httpRequest) {
        UserResponse loggedUser = service.login(request, session);
        httpRequest.changeSessionId();
        return ResponseEntity.ok(loggedUser);
    }
}

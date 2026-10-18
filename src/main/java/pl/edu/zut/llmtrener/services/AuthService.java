package pl.edu.zut.llmtrener.services;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import pl.edu.zut.llmtrener.dtos.user.LoginRequest;
import pl.edu.zut.llmtrener.dtos.user.UserResponse;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.exceptions.WrongCredentialsException;
import pl.edu.zut.llmtrener.repositories.UserRepository;

@Service
public class AuthService {

    private final UserRepository repository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository repository, BCryptPasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = repository.findByEmail(normalizedEmail).orElseThrow(() -> new WrongCredentialsException());
        if  (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new WrongCredentialsException();
        }
        return UserResponse.fromEntity(user);
    }
}

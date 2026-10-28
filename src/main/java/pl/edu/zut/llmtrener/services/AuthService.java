package pl.edu.zut.llmtrener.services;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import pl.edu.zut.llmtrener.dtos.user.LoginRequest;
import pl.edu.zut.llmtrener.dtos.user.UserResponse;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.exceptions.WrongCredentialsException;
import pl.edu.zut.llmtrener.repositories.UserRepository;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository repository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository repository, BCryptPasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse login(LoginRequest request, HttpSession session) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = repository.findByEmail(normalizedEmail).orElseThrow(() -> new WrongCredentialsException());
        if  (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new WrongCredentialsException();
        }

        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(user.getId(), null, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext);

        return UserResponse.fromEntity(user);
    }
}

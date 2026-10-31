package pl.edu.zut.llmtrener.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.user.ChangePasswordRequest;
import pl.edu.zut.llmtrener.dtos.user.UserCreateRequest;
import pl.edu.zut.llmtrener.dtos.user.UserResponse;
import pl.edu.zut.llmtrener.dtos.user.UserUpdateRequest;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.entities.enums.Role;
import pl.edu.zut.llmtrener.exceptions.EmailAlreadyExistsException;
import pl.edu.zut.llmtrener.exceptions.UserNotFoundException;
import pl.edu.zut.llmtrener.exceptions.WrongCredentialsException;
import pl.edu.zut.llmtrener.repositories.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, BCryptPasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> getAllUsers() {
        return repository.findAll().stream().map(UserResponse::fromEntity).toList();
    }

    public UserResponse getUserById(Long id) {
        return repository.findById(id)
                .map(UserResponse::fromEntity)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (repository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        User newUser = new User();
        newUser.setName(request.name());
        newUser.setEmail(normalizedEmail);
        newUser.setPassword(passwordEncoder.encode(request.password()));
        newUser.setGender(request.gender());
        newUser.setBirthDate(request.birthDate());
        newUser.setHeight(request.height());
        newUser.setWeight(request.weight());
        newUser.setGoal(request.goal());
        newUser.setAdvancementLevel(request.advancementLevel());
        newUser.setRole(Role.USER);
        return UserResponse.fromEntity(repository.save(newUser));
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        String normalizedEmail = request.email().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && repository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        user.setName(request.name());
        user.setEmail(normalizedEmail);
        user.setGender(request.gender());
        user.setBirthDate(request.birthDate());
        user.setHeight(request.height());
        user.setWeight(request.weight());
        user.setGoal(request.goal());
        user.setAdvancementLevel(request.advancementLevel());
        return UserResponse.fromEntity(repository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public UserResponse getMe() {
        return getUserById(getLoggedInUserId());
    }

    @Transactional
    public UserResponse updateMe(UserUpdateRequest request) {
        return updateUser(getLoggedInUserId(), request);
    }

    @Transactional
    public void deleteMe() {
        deleteUser(getLoggedInUserId());
    }

    private Long getLoggedInUserId() {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        return (Long) authentication.getPrincipal();
    }

    @Transactional
    public void updateMyPassword(ChangePasswordRequest request) {
        Long userId = getLoggedInUserId();
        User user = repository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new WrongCredentialsException();
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        repository.save(user);
    }
}

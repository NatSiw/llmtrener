package pl.edu.zut.llmtrener.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.user.UserCreateRequest;
import pl.edu.zut.llmtrener.dtos.user.UserResponse;
import pl.edu.zut.llmtrener.dtos.user.UserUpdateRequest;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.entities.enums.Role;
import pl.edu.zut.llmtrener.exceptions.EmailAlreadyExistsException;
import pl.edu.zut.llmtrener.exceptions.UserNotFoundException;
import pl.edu.zut.llmtrener.repositories.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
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
    public UserResponse createUser(UserCreateRequest user) {
        String normalizedEmail = user.email().trim().toLowerCase();
        if (repository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        User newUser = new User();
        newUser.setName(user.name());
        newUser.setEmail(normalizedEmail);
        newUser.setPassword(user.password());
        newUser.setGender(user.gender());
        newUser.setBirthDate(user.birthDate());
        newUser.setHeight(user.height());
        newUser.setWeight(user.weight());
        newUser.setGoal(user.goal());
        newUser.setAdvancementLevel(user.advancementLevel());
        newUser.setRole(Role.USER);
        return UserResponse.fromEntity(repository.save(newUser));
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest updatedUser) {
        User user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        String normalizedEmail = updatedUser.email().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && repository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        user.setName(updatedUser.name());
        user.setEmail(normalizedEmail);
        user.setGender(updatedUser.gender());
        user.setBirthDate(updatedUser.birthDate());
        user.setHeight(updatedUser.height());
        user.setWeight(updatedUser.weight());
        user.setGoal(updatedUser.goal());
        user.setAdvancementLevel(updatedUser.advancementLevel());
        return UserResponse.fromEntity(repository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        repository.deleteById(id);
    }
}

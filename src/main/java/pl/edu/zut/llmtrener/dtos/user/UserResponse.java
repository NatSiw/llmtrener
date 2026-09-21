package pl.edu.zut.llmtrener.dtos.user;

import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.FitnessGoal;
import pl.edu.zut.llmtrener.entities.enums.Gender;
import pl.edu.zut.llmtrener.entities.enums.Role;

import java.time.LocalDate;

public record UserResponse(
        Long id,
        String name,
        String email,
        Gender gender,
        LocalDate birthDate,
        Integer age,
        Integer height,
        Double weight,
        FitnessGoal goal,
        AdvancementLevel advancementLevel,
        Role role
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getGender(),
                user.getBirthDate(),
                user.getAge(),
                user.getHeight(),
                user.getWeight(),
                user.getGoal(),
                user.getAdvancementLevel(),
                user.getRole()
        );
    }
}

package pl.edu.zut.llmtrener.repositories;

import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import pl.edu.zut.llmtrener.entities.User;

public interface UserRepository extends JpaRepositoryImplementation<User,Long> {
}

package pl.edu.zut.llmtrener.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.zut.llmtrener.entities.Exercise;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
}

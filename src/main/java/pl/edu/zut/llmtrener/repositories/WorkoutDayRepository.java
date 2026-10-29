package pl.edu.zut.llmtrener.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.zut.llmtrener.entities.WorkoutDay;

import java.util.List;

public interface WorkoutDayRepository extends JpaRepository<WorkoutDay, Long> {
    List<WorkoutDay> findByUserId(Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
}

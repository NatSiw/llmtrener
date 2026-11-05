package pl.edu.zut.llmtrener.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.zut.llmtrener.entities.WorkoutDay;

import java.time.LocalDate;
import java.util.List;

public interface WorkoutDayRepository extends JpaRepository<WorkoutDay, Long> {
    List<WorkoutDay> findByUserId(Long userId);
    List<WorkoutDay> findByUserIdAndDateAfter(Long userId, LocalDate date);
    boolean existsByIdAndUserId(Long id, Long userId);
}

package pl.edu.zut.llmtrener.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.zut.llmtrener.entities.WorkoutDay;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutDayRepository extends JpaRepository<WorkoutDay, Long> {
    List<WorkoutDay> findByUserId(Long userId);
    List<WorkoutDay> findByUserIdAndDateAfter(Long userId, LocalDate date);
    boolean existsByUserIdAndDate(Long userId, LocalDate date);
    boolean existsByIdAndUserId(Long id, Long userId);
    Optional<WorkoutDay> findFirstByUserIdAndStatusOrderByDateDesc(Long userId, WorkoutStatus status);
    void deleteByUserIdAndStatusAndDateAfter(Long userId, WorkoutStatus status, LocalDate date);
}
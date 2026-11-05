package pl.edu.zut.llmtrener.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.zut.llmtrener.entities.HealthStatus;

import java.time.LocalDate;
import java.util.List;

public interface HealthStatusRepository extends JpaRepository<HealthStatus, Long> {
    List<HealthStatus> findByUserId(Long userId);
    List<HealthStatus> findByUserIdAndDateAfter(Long userId, LocalDate date);
    boolean existsByUserIdAndDate(Long userId, LocalDate date);
    boolean existsByIdAndUserId(Long id, Long userId);
}

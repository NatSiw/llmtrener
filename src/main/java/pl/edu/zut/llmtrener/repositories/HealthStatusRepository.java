package pl.edu.zut.llmtrener.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.zut.llmtrener.entities.HealthStatus;

public interface HealthStatusRepository extends JpaRepository<HealthStatus,Long> {
}

package pl.edu.zut.llmtrener.services;

import org.springframework.stereotype.Service;
import pl.edu.zut.llmtrener.entities.HealthStatus;
import pl.edu.zut.llmtrener.repositories.HealthStatusRepository;

import java.util.List;

@Service
public class HealthStatusService {

    private final HealthStatusRepository repository;

    public HealthStatusService(HealthStatusRepository repository) {
        this.repository = repository;
    }

    public List<HealthStatus> getAllHealthStatuses() {
        return repository.findAll();
    }

    public HealthStatus getHealthStatusById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public HealthStatus createHealthStatus(HealthStatus healthStatus) {
        return repository.save(healthStatus);
    }

    public HealthStatus updateHealthStatus(Long id, HealthStatus healthStatusDetails) {
        return repository.findById(id).map(healthStatus -> {
            healthStatus.setUser(healthStatusDetails.getUser());
            healthStatus.setDate(healthStatusDetails.getDate());
            healthStatus.setWellbeing(healthStatusDetails.getWellbeing());
            healthStatus.setSleepQuality(healthStatusDetails.getSleepQuality());
            healthStatus.setPhysicalExhaustion(healthStatusDetails.getPhysicalExhaustion());
            return repository.save(healthStatus);
        }).orElse(null);
    }

    public void deleteHealthStatus(Long id) {
        repository.deleteById(id);
    }
}
package pl.edu.zut.llmtrener.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.zut.llmtrener.entities.HealthStatus;
import pl.edu.zut.llmtrener.services.HealthStatusService;

import java.util.List;

@RestController
@RequestMapping("/health-statuses")
public class HealthStatusController {
    private final HealthStatusService service;

    public HealthStatusController(HealthStatusService service) {
        this.service = service;
    }

    @GetMapping
    public List<HealthStatus> getAllHealthStatuses() {
        return service.getAllHealthStatuses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthStatus> getHealthStatus(@PathVariable Long id) {
        HealthStatus healthStatus = service.getHealthStatusById(id);
        return healthStatus != null ? ResponseEntity.ok(healthStatus) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public HealthStatus createHealthStatus(@RequestBody HealthStatus healthStatus) {
        return service.createHealthStatus(healthStatus);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HealthStatus> updateHealthStatus(@PathVariable Long id, @RequestBody HealthStatus healthStatus) {
        HealthStatus updatedHealthStatus = service.updateHealthStatus(id, healthStatus);
        return updatedHealthStatus != null ? ResponseEntity.ok(updatedHealthStatus) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHealthStatus(@PathVariable Long id) {
        service.deleteHealthStatus(id);
        return ResponseEntity.noContent().build();
    }
}
package pl.edu.zut.llmtrener.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusCreateRequest;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusUpdateRequest;
import pl.edu.zut.llmtrener.dtos.healthstatus.MyHealthStatusCreateRequest;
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
    public ResponseEntity<List<HealthStatusResponse>> getAllHealthStatuses(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return ResponseEntity.ok(service.getHealthStatusesByUserId(userId));
        }
        return ResponseEntity.ok(service.getAllHealthStatuses());
    }

    @GetMapping("/me")
    public ResponseEntity<List<HealthStatusResponse>> getMyHealthStatuses() {
        return ResponseEntity.ok(service.getMyHealthStatuses());
    }

    @PostMapping("/me")
    public ResponseEntity<HealthStatusResponse> createMyHealthStatus(@Valid @RequestBody MyHealthStatusCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createMyHealthStatus(request));
    }

    @PutMapping("/me/{id}")
    public ResponseEntity<HealthStatusResponse> updateMyHealthStatus(@PathVariable Long id, @Valid @RequestBody HealthStatusUpdateRequest request) {
        return ResponseEntity.ok(service.updateMyHealthStatus(id, request));
    }

    @DeleteMapping("/me/{id}")
    public ResponseEntity<Void> deleteMyHealthStatus(@PathVariable Long id) {
        service.deleteMyHealthStatus(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthStatusResponse> getHealthStatus(@PathVariable Long id) {
        return ResponseEntity.ok(service.getHealthStatusById(id));
    }

    @PostMapping
    public ResponseEntity<HealthStatusResponse> createHealthStatus(@Valid @RequestBody HealthStatusCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createHealthStatus(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HealthStatusResponse> updateHealthStatus(@PathVariable Long id, @Valid @RequestBody HealthStatusUpdateRequest request) {
        return ResponseEntity.ok(service.updateHealthStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHealthStatus(@PathVariable Long id) {
        service.deleteHealthStatus(id);
        return ResponseEntity.noContent().build();
    }
}

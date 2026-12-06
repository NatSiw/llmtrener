package pl.edu.zut.llmtrener.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.zut.llmtrener.dtos.llm.PlanStatistics;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayUpdateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.MyWorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutSummaryResponse;
import pl.edu.zut.llmtrener.services.WorkoutDayService;

import java.util.List;

@RestController
@RequestMapping("/workout-days")
public class WorkoutDayController {

    private final WorkoutDayService service;

    public WorkoutDayController(WorkoutDayService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<WorkoutDayResponse>> getAllWorkoutDays(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return ResponseEntity.ok(service.getWorkoutDaysByUserId(userId));
        }
        return ResponseEntity.ok(service.getAllWorkoutDays());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkoutDayResponse> getWorkoutDay(@PathVariable Long id) {
        return ResponseEntity.ok(service.getWorkoutDayById(id));
    }

    @GetMapping("/me")
    public ResponseEntity<List<WorkoutDayResponse>> getMyWorkoutDays() {
        return ResponseEntity.ok(service.getMyWorkoutDays());
    }

    @GetMapping("/me/summary")
    public ResponseEntity<WorkoutSummaryResponse> getMySummary() {
        return ResponseEntity.ok(service.getMySummary());
    }

    @GetMapping("/me/statistics")
    public ResponseEntity<PlanStatistics> getMyStatistics() {
        return ResponseEntity.ok(service.getMyStatistics());
    }

    @PostMapping("/me")
    public ResponseEntity<WorkoutDayResponse> createMyWorkoutDay(@Valid @RequestBody MyWorkoutDayCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createMyWorkoutDay(request));
    }

    @PostMapping("/me/repeat")
    public ResponseEntity<List<WorkoutDayResponse>> createMyWorkoutDays(@RequestBody @NotEmpty(message = "Lista treningów nie może być pusta.") List<@Valid MyWorkoutDayCreateRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createMyWorkoutDays(requests));
    }

    @PutMapping("/me/{id}")
    public ResponseEntity<WorkoutDayResponse> updateMyWorkoutDay(@PathVariable Long id, @Valid @RequestBody WorkoutDayUpdateRequest request) {
        return ResponseEntity.ok(service.updateMyWorkoutDay(id, request));
    }

    @DeleteMapping("/me/{id}")
    public ResponseEntity<Void> deleteMyWorkoutDay(@PathVariable Long id) {
        service.deleteMyWorkoutDay(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<WorkoutDayResponse> createWorkoutDay(@Valid @RequestBody WorkoutDayCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createWorkoutDay(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkoutDayResponse> updateWorkoutDay(@PathVariable Long id, @Valid @RequestBody WorkoutDayUpdateRequest request) {
        return ResponseEntity.ok(service.updateWorkoutDay(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkoutDay(@PathVariable Long id) {
        service.deleteWorkoutDay(id);
        return ResponseEntity.noContent().build();
    }
}

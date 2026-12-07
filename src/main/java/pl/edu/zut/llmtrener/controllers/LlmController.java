package pl.edu.zut.llmtrener.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.zut.llmtrener.dtos.llm.FilteredPlanResponse;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersPreferencesRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.MyWorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.services.LlmService;
import pl.edu.zut.llmtrener.services.WorkoutDayService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/ai")
public class LlmController {

    private final LlmService service;
    private final WorkoutDayService workoutDayService;

    public LlmController(LlmService service, WorkoutDayService workoutDayService) {
        this.service = service;
        this.workoutDayService = workoutDayService;
    }

    @PostMapping("/plan")
    public ResponseEntity<FilteredPlanResponse> generatePlan(@Valid @RequestBody PlanUsersPreferencesRequest request) {
        return ResponseEntity.ok(service.generatePlan(request, workoutDayService.getPlanStartDate(request.replaceCurrentPlan())));
    }

    @PostMapping("/plan/accept")
    public ResponseEntity<List<WorkoutDayResponse>> acceptPlan(@RequestBody @NotEmpty(message = "Plan nie może być pusty.") List<@Valid MyWorkoutDayCreateRequest> requests, @RequestParam(defaultValue = "false") boolean replaceCurrentPlan, @RequestParam Equipment equipment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutDayService.acceptAiPlan(requests, replaceCurrentPlan, equipment));
    }

    @GetMapping("/plan/start-date")
    public ResponseEntity<LocalDate> getPlanStartDate(@RequestParam(defaultValue = "false") boolean replaceCurrentPlan) {
        return ResponseEntity.ok(workoutDayService.getPlanStartDate(replaceCurrentPlan));
    }
}

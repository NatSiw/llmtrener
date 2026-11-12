package pl.edu.zut.llmtrener.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.zut.llmtrener.dtos.llm.PlanLlmProposition;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersPreferencesRequest;
import pl.edu.zut.llmtrener.services.LlmService;

@RestController
@RequestMapping("/ai")
public class LlmController {

    private final LlmService service;

    public LlmController(LlmService service) {
        this.service = service;
    }

    @PostMapping("/plan")
    public ResponseEntity<PlanLlmProposition> generatePlan(@Valid @RequestBody PlanUsersPreferencesRequest request) {
        return ResponseEntity.ok(service.generatePlan(request));
    }
}

package pl.edu.zut.llmtrener.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.zut.llmtrener.services.LlmService;

@RestController
@RequestMapping("/ai")
public class LlmController {

    private final LlmService service;

    public LlmController(LlmService service) {
        this.service = service;
    }

    @GetMapping()
    String getMessage() {
        return service.getMessage("say hello in polish");
    }

}

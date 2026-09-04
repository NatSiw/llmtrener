package pl.edu.zut.llmtrener.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.services.ExerciseService;

import java.util.List;

@RestController
@RequestMapping("/exercises")
public class ExerciseController {
    private final ExerciseService service;

    public ExerciseController(ExerciseService service) {
        this.service = service;
    }

    @GetMapping
    public List<Exercise> getAllExercises() {
        return service.getAllExercises();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Exercise> getExercise(@PathVariable Long id) {
        Exercise exercise = service.getExerciseById(id);
        return exercise != null ? ResponseEntity.ok(exercise) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Exercise createExercise(@RequestBody Exercise exercise) {
        return service.createExercise(exercise);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Exercise> updateExercise(@PathVariable Long id, @RequestBody Exercise exercise) {
        Exercise updatedExercise = service.updateExercise(id, exercise);
        return updatedExercise != null ? ResponseEntity.ok(updatedExercise) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExercise(@PathVariable Long id) {
        service.deleteExercise(id);
        return ResponseEntity.noContent().build();
    }
}
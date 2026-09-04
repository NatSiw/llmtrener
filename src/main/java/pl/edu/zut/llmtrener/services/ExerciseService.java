package pl.edu.zut.llmtrener.services;

import org.springframework.stereotype.Service;
import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;

import java.util.List;

@Service
public class ExerciseService {

    private final ExerciseRepository repository;

    public ExerciseService(ExerciseRepository repository) {
        this.repository = repository;
    }

    public List<Exercise> getAllExercises() {
        return repository.findAll();
    }

    public Exercise getExerciseById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Exercise createExercise(Exercise exercise) {
        return repository.save(exercise);
    }

    public Exercise updateExercise(Long id, Exercise exerciseDetails) {
        return repository.findById(id).map(exercise -> {
            exercise.setName(exerciseDetails.getName());
            exercise.setDescription(exerciseDetails.getDescription());
            exercise.setCategory(exerciseDetails.getCategory());
            exercise.setMuscleGroup(exerciseDetails.getMuscleGroup());
            exercise.setAdvancementLevel(exerciseDetails.getAdvancementLevel());
            exercise.setMET(exerciseDetails.getMET());
            exercise.setEquipmentNeeded(exerciseDetails.isEquipmentNeeded());
            return repository.save(exercise);
        }).orElse(null);
    }

    public void deleteExercise(Long id) {
        repository.deleteById(id);
    }
}
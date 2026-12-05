package pl.edu.zut.llmtrener.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.exercise.ExerciseCreateRequest;
import pl.edu.zut.llmtrener.dtos.exercise.ExerciseResponse;
import pl.edu.zut.llmtrener.dtos.exercise.ExerciseUpdateRequest;
import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.exceptions.ExerciseAlreadyExistsException;
import pl.edu.zut.llmtrener.exceptions.ExerciseNotFoundException;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;

import java.util.List;

@Service
public class ExerciseService {

    private final ExerciseRepository repository;

    public ExerciseService(ExerciseRepository repository) {
        this.repository = repository;
    }

    public List<ExerciseResponse> getAllExercises() {
        return repository.findAll().stream()
                .map(ExerciseResponse::fromEntity)
                .toList();
    }

    public ExerciseResponse getExerciseById(Long id) {
        return repository.findById(id)
                .map(ExerciseResponse::fromEntity)
                .orElseThrow(() -> new ExerciseNotFoundException(id));
    }

    @Transactional
    public ExerciseResponse createExercise(ExerciseCreateRequest request) {
        if (repository.existsByName(request.name())) {
            throw new ExerciseAlreadyExistsException(request.name());
        }

        Exercise exercise = new Exercise();
        exercise.setName(request.name());
        exercise.setType(request.type());
        exercise.setDescription(request.description());
        exercise.setCategory(request.category());
        exercise.setMuscleGroup(request.muscleGroup());
        exercise.setAdvancementLevel(request.advancementLevel());
        exercise.setMet(request.met());
        exercise.setEquipment(request.equipment());
        return ExerciseResponse.fromEntity(repository.save(exercise));
    }

    @Transactional
    public ExerciseResponse updateExercise(Long id, ExerciseUpdateRequest request) {
        Exercise exercise = repository.findById(id)
                .orElseThrow(() -> new ExerciseNotFoundException(id));

        if (!exercise.getName().equals(request.name()) && repository.existsByName(request.name())) {
            throw new ExerciseAlreadyExistsException(request.name());
        }

        exercise.setName(request.name());
        exercise.setType(request.type());
        exercise.setDescription(request.description());
        exercise.setCategory(request.category());
        exercise.setMuscleGroup(request.muscleGroup());
        exercise.setAdvancementLevel(request.advancementLevel());
        exercise.setMet(request.met());
        exercise.setEquipment(request.equipment());
        return ExerciseResponse.fromEntity(repository.save(exercise));
    }

    @Transactional
    public void deleteExercise(Long id) {
        if (!repository.existsById(id)) {
            throw new ExerciseNotFoundException(id);
        }
        repository.deleteById(id);
    }
}

package pl.edu.zut.llmtrener.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayUpdateRequest;
import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.entities.WorkoutDay;
import pl.edu.zut.llmtrener.entities.WorkoutExercise;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;
import pl.edu.zut.llmtrener.exceptions.ExerciseNotFoundException;
import pl.edu.zut.llmtrener.exceptions.UserNotFoundException;
import pl.edu.zut.llmtrener.exceptions.WorkoutDayNotFoundException;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;
import pl.edu.zut.llmtrener.repositories.UserRepository;
import pl.edu.zut.llmtrener.repositories.WorkoutDayRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class WorkoutDayService {

    private final WorkoutDayRepository workoutDayRepository;
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;

    public WorkoutDayService(WorkoutDayRepository workoutDayRepository,
                             UserRepository userRepository,
                             ExerciseRepository exerciseRepository) {
        this.workoutDayRepository = workoutDayRepository;
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
    }

    public List<WorkoutDayResponse> getAllWorkoutDays() {
        return workoutDayRepository.findAll().stream()
                .map(WorkoutDayResponse::fromEntity)
                .toList();
    }

    public WorkoutDayResponse getWorkoutDayById(Long id) {
        return workoutDayRepository.findById(id)
                .map(WorkoutDayResponse::fromEntity)
                .orElseThrow(() -> new WorkoutDayNotFoundException(id));
    }

    public List<WorkoutDayResponse> getWorkoutDaysByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return workoutDayRepository.findByUserId(userId).stream()
                .map(WorkoutDayResponse::fromEntity)
                .toList();
    }

    @Transactional
    public WorkoutDayResponse createWorkoutDay(WorkoutDayCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException(request.userId()));

        WorkoutDay workoutDay = new WorkoutDay();
        workoutDay.setUser(user);
        workoutDay.setDate(request.date());
        workoutDay.setName(request.name());
        workoutDay.setStatus(request.status() != null ? request.status() : WorkoutStatus.PLANNED);
        workoutDay.setRpe(request.rpe());
        workoutDay.setUserFeedback(request.userFeedback());

        if (request.exercises() != null) {
            List<WorkoutExercise> exercises = new ArrayList<>();
            for (var exerciseReq : request.exercises()) {
                Exercise exercise = exerciseRepository.findById(exerciseReq.exerciseId())
                        .orElseThrow(() -> new ExerciseNotFoundException(exerciseReq.exerciseId()));

                Double weight = exerciseReq.weightKg() != null ? exerciseReq.weightKg() : 0.0;
                WorkoutExercise we = new WorkoutExercise(
                        workoutDay,
                        exercise,
                        exerciseReq.sets(),
                        exerciseReq.reps(),
                        weight,
                        exerciseReq.durationMinutes()
                );
                exercises.add(we);
            }
            workoutDay.setExercises(exercises);
        }

        return WorkoutDayResponse.fromEntity(workoutDayRepository.save(workoutDay));
    }

    @Transactional
    public WorkoutDayResponse updateWorkoutDay(Long id, WorkoutDayUpdateRequest request) {
        WorkoutDay workoutDay = workoutDayRepository.findById(id)
                .orElseThrow(() -> new WorkoutDayNotFoundException(id));

        workoutDay.setDate(request.date());
        workoutDay.setName(request.name());
        if (request.status() != null) {
            workoutDay.setStatus(request.status());
        }
        workoutDay.setRpe(request.rpe());
        workoutDay.setUserFeedback(request.userFeedback());

        if (request.exercises() != null) {
            List<WorkoutExercise> newExercises = new ArrayList<>();
            for (var exerciseReq : request.exercises()) {
                Exercise exercise = exerciseRepository.findById(exerciseReq.exerciseId())
                        .orElseThrow(() -> new ExerciseNotFoundException(exerciseReq.exerciseId()));

                Double weight = exerciseReq.weightKg() != null ? exerciseReq.weightKg() : 0.0;
                WorkoutExercise we = new WorkoutExercise(
                        workoutDay,
                        exercise,
                        exerciseReq.sets(),
                        exerciseReq.reps(),
                        weight,
                        exerciseReq.durationMinutes()
                );
                newExercises.add(we);
            }
            workoutDay.getExercises().clear();
            workoutDay.getExercises().addAll(newExercises);
        }

        return WorkoutDayResponse.fromEntity(workoutDayRepository.save(workoutDay));
    }

    @Transactional
    public void deleteWorkoutDay(Long id) {
        if (!workoutDayRepository.existsById(id)) {
            throw new WorkoutDayNotFoundException(id);
        }
        workoutDayRepository.deleteById(id);
    }
}

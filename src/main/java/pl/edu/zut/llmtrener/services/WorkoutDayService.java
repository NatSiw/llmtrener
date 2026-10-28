package pl.edu.zut.llmtrener.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayUpdateRequest;
import pl.edu.zut.llmtrener.dtos.workoutexercise.WorkoutExerciseCreateRequest;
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

    private final WorkoutDayRepository repository;
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;

    public WorkoutDayService(WorkoutDayRepository repository,
                             UserRepository userRepository,
                             ExerciseRepository exerciseRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
    }

    public List<WorkoutDayResponse> getAllWorkoutDays() {
        return repository.findAll().stream()
                .map(WorkoutDayResponse::fromEntity)
                .toList();
    }

    public WorkoutDayResponse getWorkoutDayById(Long id) {
        return repository.findById(id)
                .map(WorkoutDayResponse::fromEntity)
                .orElseThrow(() -> new WorkoutDayNotFoundException(id));
    }

    public List<WorkoutDayResponse> getWorkoutDaysByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return repository.findByUserId(userId).stream()
                .map(WorkoutDayResponse::fromEntity)
                .toList();
    }

    public List<WorkoutDayResponse> getMyWorkoutDays() {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        return getWorkoutDaysByUserId(userId);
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
            workoutDay.setExercises(buildExercises(workoutDay, request.exercises()));
        }

        return WorkoutDayResponse.fromEntity(repository.save(workoutDay));
    }

    @Transactional
    public WorkoutDayResponse updateWorkoutDay(Long id, WorkoutDayUpdateRequest request) {
        WorkoutDay workoutDay = repository.findById(id)
                .orElseThrow(() -> new WorkoutDayNotFoundException(id));

        workoutDay.setDate(request.date());
        workoutDay.setName(request.name());
        workoutDay.setStatus(request.status());
        workoutDay.setRpe(request.rpe());
        workoutDay.setUserFeedback(request.userFeedback());

        workoutDay.getExercises().clear();
        workoutDay.getExercises().addAll(buildExercises(workoutDay, request.exercises()));

        return WorkoutDayResponse.fromEntity(repository.save(workoutDay));
    }

    @Transactional
    public void deleteWorkoutDay(Long id) {
        if (!repository.existsById(id)) {
            throw new WorkoutDayNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private List<WorkoutExercise> buildExercises(WorkoutDay workoutDay, List<WorkoutExerciseCreateRequest> requests) {
        List<WorkoutExercise> exercises = new ArrayList<>();
        for (var exerciseReq : requests) {
            Exercise exercise = exerciseRepository.findById(exerciseReq.exerciseId())
                    .orElseThrow(() -> new ExerciseNotFoundException(exerciseReq.exerciseId()));

            WorkoutExercise we = new WorkoutExercise();
            we.setWorkoutDay(workoutDay);
            we.setExercise(exercise);
            we.setSets(exerciseReq.sets());
            we.setReps(exerciseReq.reps());
            we.setWeightKg(exerciseReq.weightKg() != null ? exerciseReq.weightKg() : 0.0);
            we.setDurationMinutes(exerciseReq.durationMinutes());
            exercises.add(we);
        }
        return exercises;
    }
}

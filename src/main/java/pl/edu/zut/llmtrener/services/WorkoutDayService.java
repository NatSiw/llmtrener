package pl.edu.zut.llmtrener.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayUpdateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.MyWorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutSummaryResponse;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class WorkoutDayService {

    private static final int SUMMARY_DAYS = 30;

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
        return getWorkoutDaysByUserId(getLoggedInUserId());
    }

    public WorkoutSummaryResponse getMySummary() {
        List<WorkoutDay> workouts = repository.findByUserIdAndDateAfter(getLoggedInUserId(), LocalDate.now().minusDays(SUMMARY_DAYS));

        int completedWorkouts = 0;
        int skippedWorkouts = 0;
        long burnedKcal = 0;
        int rpeSum = 0;
        int rpeCount = 0;

        for (WorkoutDay workout : workouts) {
            if (workout.getStatus() == WorkoutStatus.COMPLETED) {
                completedWorkouts++;
                burnedKcal += workout.getEstimatedKcal();
                if (workout.getRpe() != null) {
                    rpeSum += workout.getRpe();
                    rpeCount++;
                }
            } else if (workout.getStatus() == WorkoutStatus.SKIPPED) {
                skippedWorkouts++;
            }
        }

        Double averageRpe = rpeCount > 0 ? (double) rpeSum / rpeCount : null;
        return new WorkoutSummaryResponse(completedWorkouts, skippedWorkouts, burnedKcal, averageRpe);
    }

    @Transactional
    public WorkoutDayResponse createMyWorkoutDay(MyWorkoutDayCreateRequest request) {
        WorkoutDayCreateRequest createRequest = new WorkoutDayCreateRequest(
                getLoggedInUserId(),
                request.date(),
                request.name(),
                request.status(),
                request.rpe(),
                request.userFeedback(),
                request.exercises()
        );
        return createWorkoutDay(createRequest);
    }

    @Transactional
    public List<WorkoutDayResponse> createMyWorkoutPlan(List<MyWorkoutDayCreateRequest> requests) {
        return requests.stream()
                .map(this::createMyWorkoutDay)
                .toList();
    }

    @Transactional
    public WorkoutDayResponse updateMyWorkoutDay(Long id, WorkoutDayUpdateRequest request) {
        checkIfWorkoutDayBelongsToUser(id);
        return updateWorkoutDay(id, request);
    }

    @Transactional
    public void deleteMyWorkoutDay(Long id) {
        checkIfWorkoutDayBelongsToUser(id);
        deleteWorkoutDay(id);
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

    private void checkIfWorkoutDayBelongsToUser(Long id) {
        if (!repository.existsByIdAndUserId(id, getLoggedInUserId())) {
            throw new WorkoutDayNotFoundException(id);
        }
    }

    private Long getLoggedInUserId() {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        return (Long) authentication.getPrincipal();
    }
}

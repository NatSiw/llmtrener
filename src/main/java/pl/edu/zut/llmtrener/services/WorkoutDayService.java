package pl.edu.zut.llmtrener.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.llm.PlanStatistics;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersPreferencesRequest;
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
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;
import pl.edu.zut.llmtrener.exceptions.*;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;
import pl.edu.zut.llmtrener.repositories.HealthStatusRepository;
import pl.edu.zut.llmtrener.repositories.UserRepository;
import pl.edu.zut.llmtrener.repositories.WorkoutDayRepository;
import pl.edu.zut.llmtrener.statistics.StatisticsCalculator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class WorkoutDayService {

    private static final int SUMMARY_DAYS = 30;
    private final WorkoutDayRepository repository;
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final HealthStatusRepository healthStatusRepository;

    public WorkoutDayService(WorkoutDayRepository repository,
                             UserRepository userRepository,
                             ExerciseRepository exerciseRepository,
                             HealthStatusRepository healthStatusRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
        this.healthStatusRepository = healthStatusRepository;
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

        Double averageRpe = rpeCount > 0 ? StatisticsCalculator.round((double) rpeSum / rpeCount) : null;
        return new WorkoutSummaryResponse(completedWorkouts, skippedWorkouts, burnedKcal, averageRpe);
    }

    public PlanStatistics getMyStatistics() {
        Long userId = getLoggedInUserId();
        LocalDate since = LocalDate.now().minusDays(SUMMARY_DAYS);

        List<HealthStatusResponse> statuses = healthStatusRepository.findByUserIdAndDateAfter(userId, since)
                .stream().map(HealthStatusResponse::fromEntity).toList();
        List<WorkoutDayResponse> workouts = repository.findByUserIdAndDateAfter(userId, since)
                .stream().map(WorkoutDayResponse::fromEntity).toList();

        return StatisticsCalculator.calculate(statuses, workouts);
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
    public List<WorkoutDayResponse> createMyWorkoutDays(List<MyWorkoutDayCreateRequest> requests) {
        List<WorkoutDayResponse> savedWorkouts = new ArrayList<>();
        for (MyWorkoutDayCreateRequest request : requests) {
            savedWorkouts.add(createMyWorkoutDay(request));
        }
        return savedWorkouts;
    }

    @Transactional
    public List<WorkoutDayResponse> acceptAiPlan(List<MyWorkoutDayCreateRequest> requests, boolean replaceCurrentPlan, Equipment equipment) {
        checkIfAiPlanExercisesAreAllowed(requests, equipment);
        checkIfAiPlanStartsOnTime(requests, replaceCurrentPlan);
        if (replaceCurrentPlan) {
            repository.deleteByUserIdAndStatusAndDateAfter(getLoggedInUserId(), WorkoutStatus.PLANNED, LocalDate.now());
        }

        List<WorkoutDayResponse> savedWorkouts = new ArrayList<>();
        for (MyWorkoutDayCreateRequest workout : requests) {
            MyWorkoutDayCreateRequest workoutAfterFix = new MyWorkoutDayCreateRequest(
                    workout.date(),
                    workout.name(),
                    WorkoutStatus.PLANNED,
                    null,
                    null,
                    workout.exercises()
            );
            savedWorkouts.add(createMyWorkoutDay(workoutAfterFix));
        }
        return savedWorkouts;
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

        if (repository.existsByUserIdAndDate(request.userId(), request.date())) {
            throw new WorkoutDayAlreadyExistsException(request.date());
        }

        WorkoutDay workoutDay = new WorkoutDay();
        workoutDay.setUser(user);
        workoutDay.setDate(request.date());
        workoutDay.setName(request.name());
        WorkoutStatus status = request.status() != null ? request.status() : WorkoutStatus.PLANNED;
        checkIfFutureWorkoutIsPlanned(request.date(), status, request.rpe(), request.userFeedback());
        workoutDay.setStatus(status);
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

        Long userId = workoutDay.getUser().getId();
        if (!workoutDay.getDate().equals(request.date())
                && repository.existsByUserIdAndDate(userId, request.date())) {
            throw new WorkoutDayAlreadyExistsException(request.date());
        }

        checkIfFutureWorkoutIsPlanned(request.date(), request.status(), request.rpe(), request.userFeedback());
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

            boolean bothEmpty = exerciseReq.reps() == null && exerciseReq.durationMinutes() == null;
            boolean bothFilled = exerciseReq.reps() != null && exerciseReq.durationMinutes() != null;
            if (bothEmpty || bothFilled) {
                throw new InvalidWorkoutExerciseException(exercise.getName());
            }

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

    private void checkIfAiPlanExercisesAreAllowed(List<MyWorkoutDayCreateRequest> requests, Equipment equipment) {
        User user = userRepository.findById(getLoggedInUserId()).orElseThrow(() -> new UserNotFoundException(getLoggedInUserId()));
        List<AdvancementLevel> allowedLevels = user.getAdvancementLevel().getAllowedLevels();
        List<Equipment> allowedEquipment = equipment.getAllowedEquipment();

        for (MyWorkoutDayCreateRequest workout : requests) {
            if (workout.exercises() == null) {
                continue;
            }
            for (WorkoutExerciseCreateRequest exerciseRequest : workout.exercises()) {
                Exercise exercise = exerciseRepository.findById(exerciseRequest.exerciseId())
                        .orElseThrow(() -> new ExerciseNotFoundException(exerciseRequest.exerciseId()));
                if (!allowedLevels.contains(exercise.getAdvancementLevel())) {
                    throw new ExerciseTooAdvancedException(exercise.getName(), user.getAdvancementLevel());
                }
                if (!allowedEquipment.contains(exercise.getEquipment())) {
                    throw new ExerciseEquipmentNotAllowedException(exercise.getName(), equipment);
                }
            }
        }
    }

    private void checkIfAiPlanStartsOnTime(List<MyWorkoutDayCreateRequest> requests, boolean replaceCurrentPlan) {
        LocalDate planStartDate = getPlanStartDate(replaceCurrentPlan);
        for (MyWorkoutDayCreateRequest workout : requests) {
            if (workout.date().isBefore(planStartDate)) {
                throw new PlanDateConflictException(workout.date(), planStartDate);
            }
        }
    }

    public LocalDate getPlanStartDate(boolean replaceCurrentPlan) {
        Long userId = getLoggedInUserId();
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        if (replaceCurrentPlan) {
            return tomorrow;
        }
        Optional<WorkoutDay> lastPlanned = repository.findFirstByUserIdAndStatusOrderByDateDesc(userId, WorkoutStatus.PLANNED);
        if (lastPlanned.isPresent() && !lastPlanned.get().getDate().isBefore(tomorrow)) {
            return lastPlanned.get().getDate().plusDays(1);
        }
        return tomorrow;
    }

    private void checkIfFutureWorkoutIsPlanned(LocalDate date, WorkoutStatus status, Integer rpe, String userFeedback) {
        boolean hasFeedback = userFeedback != null && !userFeedback.isBlank();
        if (date.isAfter(LocalDate.now()) && (status != WorkoutStatus.PLANNED || rpe != null || hasFeedback)) {
            throw new FutureWorkoutStatusException(date);
        }
    }

}

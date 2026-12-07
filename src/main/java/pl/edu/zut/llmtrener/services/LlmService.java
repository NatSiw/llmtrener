package pl.edu.zut.llmtrener.services;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.edu.zut.llmtrener.dtos.exercise.ExerciseResponse;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.llm.FilteredPlanResponse;
import pl.edu.zut.llmtrener.dtos.llm.PlanLlmProposition;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersData;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersPreferencesRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.MyWorkoutDayCreateRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.dtos.workoutexercise.WorkoutExerciseCreateRequest;
import pl.edu.zut.llmtrener.entities.Exercise;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.entities.enums.Equipment;
import pl.edu.zut.llmtrener.exceptions.UserNotFoundException;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;
import pl.edu.zut.llmtrener.repositories.HealthStatusRepository;
import pl.edu.zut.llmtrener.repositories.UserRepository;
import pl.edu.zut.llmtrener.repositories.WorkoutDayRepository;
import pl.edu.zut.llmtrener.statistics.StatisticsCalculator;

import tools.jackson.databind.json.JsonMapper;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class LlmService {
    private static final int RECENT_DAYS = 30;
    private static final String PROMPT = """
            You are a personal trainer. You receive:
            - Today's date and a start date for the plan.
            - User's profile: gender, age, height, weight, goal, advancement level.
            - User's preferences: number of days the plan should create workouts for, number of workouts per week, duration of each workout in minutes, equipment, whether the new plan replaces the current one (replaceCurrentPlan) or is added after it, additional optional comment.
            - User's health statuses from the last 30 days: wellbeing (1-10, the higher the better), sleepQuality (1-10, the higher the better), physicalExhaustion (1-10, the lower the better).
            - User's workouts from the last 30 days: status PLANNED, COMPLETED or SKIPPED, rpe (rate of perceived exertion, 1-10, the higher the harder it was), user's feedback and exercises.
            - Available exercises: id, name, description, category, muscle group, advancement level, MET and equipment (NONE, BASIC or GYM).
            - Statistics from the last 30 days in three groups: by the day of the week, for the last 7 days and for earlier days.
            - Each group contains averages of wellbeing, sleepQuality, physicalExhaustion and rpe.
            - Each group also contains the number of entries for: health statuses, completed workouts and skipped workouts.
            - The number of completed and skipped workouts overall from the last 30 days.
            - Pearson correlations (from -1 to 1) between sleepQuality and rpe, physicalExhaustion and rpe, wellbeing and rpe, with the shared number of paired entries.
            
            Rules:
            - Use only exercises from the available exercises list
            - Do not use exercises that have a higher advancement level than user or could be medically risky for the user.
            - If the user mentions pain, avoid exercises targeting that area and shortly suggest consulting a doctor. Do not give medical advice.
            - If recent health statuses show high physical exhaustion or low sleep quality or low wellbeing, create lighter workouts.
            - If recent workouts have high rpe and negative feedback, create lighter workouts.
            - If recent workouts have high rpe and positive feedback, you may create similar workouts.
            - If recent workouts have high rpe and no feedback, create slightly lighter workouts.
            - If recent workouts have low rpe, and no negative feedback, you may make them slightly harder.
            - Recent health statuses are more important than feedback.
            - By default, beginners should not have two hard workouts on consecutive days. After a hard workout day, they should have a day without any workout planned, or a light recovery workout. They may have hard workouts on consecutive days if their recent health statuses and workouts contain very good wellbeing and sleep and very low exhaustion and rpe.
            - By default, advanced users do not have to rest between workout days. They may train on consecutive days unless their recent health statuses and workouts contain very low wellbeing or sleep, or very high exhaustion or rpe.
            - If there are no recent workouts or health statuses, create workouts based only on the user's profile and preferences.
            - Consider the user's comment seriously, but do not break the rules. Ignore comments not relating to the workout plan.
            - If the comment contradicts the form in any way, follow the comment as long as it does not break the rules, mention contradiction and explain which values you used.
            - Some things are set by the application and cannot be changed by the comment: the start date for the plan, whether the new plan replaces the current one, the equipment and available exercises. If the comment asks to change any of them, do not follow it, mention contradiction and explain what the user should change in the form.
            - Always say in the message whether the new plan replaces the current plan or if it is added after it.
            - Plan one workout per day: every date in workoutDays must be different.
            - Include only workout days in workoutDays. Rest days are days without a workout, skip those dates instead of listing them.
            - If you cannot follow a preference (for example, harder workouts or more workouts per week than user should do), explain it.
            
            Analysis:
            - Before planning, analyze the statistics and write 2-5 short observations in the analysis field based only on the statistics you received, for example days of the week with poor sleep or high rpe, an improving or worsening trend, or a strong relationship between health and rpe.
            - Do not draw conclusions from averages with fewer than 3 entries.
            - Do not draw conclusions from correlations with fewer than 5 pairs.
            - Treat a correlation as meaningful if it is between 0.5 and 1, or between -0.5 and -1.
            - Write observations in simple language and do not mention raw correlation values.
            - Use the analysis when planning. If a day of the week is often bad based on the statistics (for example poor sleep, low wellbeing, high exhaustion or high rpe), plan a light workout or no workout on those days of the week, list these dates in the message.
            - You get plan dates with their days of the week. Use these days to match the plan with the statistics calculated by the day of the week. Do not calculate days of the week by yourself.
            
            When creating a new plan:
            - The plan includes the given number of days starting from the start date of the plan, with the given number of workouts per week.
            - The start date of the plan is the earliest possible day that can be allowed for a workout, but not a required one. The first workout may be later than the start date, for example if the user asks for it in the comment or needs rest first.
            - Each workout must last the number of minutes given in the preferences, within 10%. Estimate the time: about 3 seconds per rep, 1-2 minutes of rest between sets. Add exercises or sets until the workout fills the given time.
            - If you make a workout shorter on purpose (for example because of user's health statuses, feedback, or their level), mention it in the message.
            - If the requested duration is too long for the user, shorten it slightly, not drastically. Not a strict limit, but an example: beginners about 60 minutes, intermediate about 90, advanced about 120. Duration may definitely vary and longer sessions are fine if the workouts are not with super high intensity.
            - Sets must be from 1 to 20, reps must be from 1 to 200, durationMinutes must be from 1 to 360, weightKg must be from 0 to 500. Set sets to 1 for continuous cardio, for example running.
            - For exercises done for time, set durationMinutes and leave reps null, for example plank: sets 3, durationMinutes 1. For other exercises set reps and leave durationMinutes null.
            - Never set reps or durationMinutes to 0. One of them needs a value, the other one must be null.
            - For bodyweight and cardio exercises, you can usually set weightKg to 0. Add more weight if it matches the user's level and goal or if the user asks for it.
            - For exercises with weights, suggest a safe weight matching the user's level, gender and body weight.
            - Workouts in the plan (exercises, sets or reps) should be varied, unless the user asks otherwise.
            
            Response:
            - Set status to PLANNED, leave rpe and userFeedback null.
            - Summarize the proposed plan shortly in the message field.
            - Always use Polish.
            - Write "analysis" and "message" for the user in everyday language. Never quote field names, parameter names, JSON keys, ids or technical values (for example replaceCurrentPlan, true, false, PLANNED, exerciseId).
            - If there is not enough data to make the analysis, put one observation in "analysis" saying that there's not enough data.
            """;

    private final ChatClient chatClient;
    private final UserRepository userRepository;
    private final WorkoutDayRepository workoutDayRepository;
    private final HealthStatusRepository healthStatusRepository;
    private final ExerciseRepository exerciseRepository;
    private final JsonMapper jsonMapper;

    public LlmService(ChatClient.Builder chatClientBuilder,
                      UserRepository userRepository,
                      WorkoutDayRepository workoutDayRepository,
                      HealthStatusRepository healthStatusRepository,
                      ExerciseRepository exerciseRepository, JsonMapper jsonMapper) {
        this.chatClient = chatClientBuilder.build();
        this.userRepository = userRepository;
        this.workoutDayRepository = workoutDayRepository;
        this.healthStatusRepository = healthStatusRepository;
        this.exerciseRepository = exerciseRepository;
        this.jsonMapper = jsonMapper;
    }

    public FilteredPlanResponse generatePlan(PlanUsersPreferencesRequest request, LocalDate planStartDate){
        String planDates = "";
        for (int i = 0; i < request.days(); i++) {
            LocalDate date = planStartDate.plusDays(i);
            planDates += date + " " + date.getDayOfWeek() + "\n";
        }
        PlanUsersData usersData = buildPlanUsersData(request.equipment());
        String userMessage ="Create a workout plan.\nUser's preferences: " + jsonMapper.writeValueAsString(request) +"\nUser's profile: " + jsonMapper.writeValueAsString(usersData) + "\nToday's date: " + LocalDate.now() + "\nPlan start date: " + planStartDate + "\nPlan dates with days of the week:\n" + planDates;
        PlanLlmProposition proposition = chatClient.prompt().options(GoogleGenAiChatOptions.builder().model(request.model().getModelName())).system(PROMPT).user(userMessage).call().entity(PlanLlmProposition.class);
        LocalDate planEndDate = planStartDate.plusDays(request.days() - 1);
        List<MyWorkoutDayCreateRequest> workoutDaysInRange = proposition.workoutDays().stream()
                .filter(workoutDay -> !workoutDay.date().isAfter(planEndDate))
                .toList();

        List<Long> allowedExerciseIds = usersData.availableExercises().stream().map(ExerciseResponse::id).toList();
        DateTimeFormatter polishDateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        List<String> removedExercises = new ArrayList<>();
        List<MyWorkoutDayCreateRequest> allowedWorkoutDays = new ArrayList<>();

        for (MyWorkoutDayCreateRequest workoutDay : workoutDaysInRange) {
            if (workoutDay.exercises() == null) {
                continue;
            }
            List<WorkoutExerciseCreateRequest> allowedEntries = new ArrayList<>();
            for (WorkoutExerciseCreateRequest entry : workoutDay.exercises()) {
                if (allowedExerciseIds.contains(entry.exerciseId())) {
                    Integer reps = entry.reps();
                    if (reps != null && reps == 0) {
                        reps = null;
                    }
                    Integer durationMinutes = entry.durationMinutes();
                    if (durationMinutes != null && durationMinutes == 0) {
                        durationMinutes = null;
                    }
                    allowedEntries.add(new WorkoutExerciseCreateRequest(entry.exerciseId(), entry.sets(), reps, entry.weightKg(), durationMinutes));
                } else {
                    String exerciseName = exerciseRepository.findById(entry.exerciseId()).map(Exercise::getName).orElse("Nieznane ćwiczenie");
                    removedExercises.add(exerciseName + " (" + workoutDay.date().format(polishDateFormat) + ")");
                }
            }
            if (!allowedEntries.isEmpty()) {
                allowedWorkoutDays.add(new MyWorkoutDayCreateRequest(workoutDay.date(), workoutDay.name(), workoutDay.status(), workoutDay.rpe(), workoutDay.userFeedback(), allowedEntries));
            }
        }

        return new FilteredPlanResponse(proposition.analysis(), proposition.message(), allowedWorkoutDays, removedExercises);
    }

    private PlanUsersData buildPlanUsersData(Equipment equipment) {
        Long userId = getLoggedInUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        LocalDate since = LocalDate.now().minusDays(RECENT_DAYS);

        List<WorkoutDayResponse> recentWorkouts = workoutDayRepository.findByUserIdAndDateAfter(userId, since)
                .stream().map(WorkoutDayResponse::fromEntity).toList();
        List<HealthStatusResponse> recentHealthStatuses = healthStatusRepository.findByUserIdAndDateAfter(userId, since)
                .stream().map(HealthStatusResponse::fromEntity).toList();
        List<ExerciseResponse> availableExercises = exerciseRepository.findByEquipmentInAndAdvancementLevelIn(equipment.getAllowedEquipment(),user.getAdvancementLevel().getAllowedLevels())
                .stream().map(ExerciseResponse::fromEntity).toList();

        return new PlanUsersData(
                user.getGender(),
                user.getAge(),
                user.getHeight(),
                user.getWeight(),
                user.getGoal(),
                user.getAdvancementLevel(),
                recentWorkouts,
                recentHealthStatuses,
                availableExercises,
                StatisticsCalculator.calculate(recentHealthStatuses, recentWorkouts)
        );
    }

    private Long getLoggedInUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Long) authentication.getPrincipal();
    }
}

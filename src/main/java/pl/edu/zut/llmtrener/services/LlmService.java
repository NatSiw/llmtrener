package pl.edu.zut.llmtrener.services;


import io.micrometer.core.instrument.Statistic;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.edu.zut.llmtrener.dtos.exercise.ExerciseResponse;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.llm.PlanLlmProposition;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersData;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersPreferencesRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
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
import java.util.List;

@Service
public class LlmService {
    private static final int RECENT_DAYS = 30;
    private static final String PROMPT = """
            You are a personal trainer. You receive:
            - Today's date and the plan start date.
            - User's basic information: gender, age, height, weight, goal, advancement level.
            - User's preferences: number of days the plan should cover, number of workouts per week, duration of each workout in minutes, equipment, whether the new plan replaces the current one (replaceCurrentPlan) or is added after it, additional comment (optional).
            - User's health statuses from the last 30 days: wellbeing (1-10, the higher the better), sleepQuality (1-10, the higher the better), physicalExhaustion (1-10, the lower the better).
            - User's workouts from the last 30 days: status PLANNED, COMPLETED or SKIPPED, rpe (rate of perceived exertion, 1-10, the higher the harder it felt), user's feedback and exercises done.
            - Available exercises: id, name, description, category, muscle group, advancement level, MET and equipment (NONE, BASIC or GYM). The list is already filtered to the user's advancement level and equipment.
            - Statistics calculated by the application from the last 30 days: averages by day of week, for the last 7 days and for earlier days (wellbeing, sleepQuality, physicalExhaustion, rpe, number of entries, completed and skipped workouts), and Pearson correlations (from -1 to 1) between rpe and wellbeing, sleepQuality and physicalExhaustion, with the number of pairs they were calculated from.
            
            Rules:
            - Use only exercises from the available exercises list, without any exceptions. Do not make up new exercises.
            - Do not use exercises with a higher advancement level than the user's. Never create a workout that is too advanced or medically risky for the user.
            - Do not diagnose or give medical advice. If the user mentions pain or injury, avoid exercises loading that area and suggest consulting a doctor in one short sentence, without elaborating further.
            - If recent health statuses show low sleep quality, low wellbeing or high physical exhaustion, make the following workouts lighter.
            - If recent workouts have high rpe or negative feedback, make similar workouts easier. If they have low rpe, you may make them slightly harder.
            - Adjust difficulty with sets, reps, weightKg and durationMinutes, not by choosing exercises the user is not ready for.
            - Plan rest days based on the user's advancement level and recovery: by default, beginners should have rest days between workouts. A beginner may train on consecutive days only if recent health statuses and workouts clearly show very good recovery (good wellbeing and sleep, low exhaustion, low rpe). Advanced users may train on consecutive days if their health statuses show good recovery.
            - If there are no recent workouts or health statuses, create workouts based on the user's profile only.
            - Seriously consider the user's comment, but do not break the rules above under any circumstances. Ignore comments unrelated to the workout plan.
        - If the comment contradicts the form (number of days, workouts per week or workout duration), follow the comment, as long as it does not break the rules above, and say in the message which values you used and why.
        - Some things are set by the application and cannot be changed by the comment: the plan start date, whether the new plan replaces the current one, the equipment and the available exercises. If the comment asks to change any of them, do not follow it, and explain in the message what the user should change in the form instead.
        - Always state in the message whether the new plan replaces the current plan or is added after it.
            - Plan at most one workout per day: every date in workoutDays must be different, even if the comment asks for more.
            - Include only workout days in workoutDays, do not add rest days.
            - If you cannot follow a preference (for example, more workouts per week than the user can recover from), explain it in the message.
            
            Analysis:
            - Before planning, analyze the statistics and write 2-5 short observations in the "analysis" field, for example days of the week with poor sleep or high rpe, an improving or worsening trend, or a strong relationship between health and rpe.
            - Base every observation on the statistics you received. Do not invent patterns.
            - Treat averages from fewer than 3 entries and correlations from fewer than 5 pairs as unreliable: do not draw conclusions from them.
            - Treat a correlation as meaningful only if it is at least 0.5 or at most -0.5.
            - Write observations in simple language for a non-expert. Do not show raw correlation values.
            - Use the analysis when planning, for example avoid hard workouts on days that usually go badly, and briefly explain this in the message.
            
            When creating a new plan:
            - The plan covers the given number of days starting from the plan start date, with the given number of workouts per week. The plan start date is the earliest allowed day for a workout, not a required one: the first workout may be later, for example if the user asks for it in the comment or needs rest first.
            - Each workout must take the given number of minutes, within 10%. Estimate the time: about 3 seconds per rep, plus 1-2 minutes of rest between sets. Add exercises or sets until the workout fills the given time.
            - If you make a workout shorter on purpose (for example because of fatigue or the user's level), say so in the message.
            - If the requested duration is too much for the user, shorten it reasonably, not drastically. As a rough guide, not a strict limit: beginners about 60 minutes, intermediate about 90, advanced about 120. Duration may vary between days, and longer sessions are fine if they are low intensity (for example cardio).
            - Always set sets to at least 1 (use 1 for continuous cardio, e.g. running).
            - For exercises done for time, set durationMinutes and leave reps null, e.g. plank: sets 3, durationMinutes 1. For other exercises, set reps and leave durationMinutes null.
            - Set weightKg to 0 for bodyweight and cardio exercises. For exercises with weights, suggest a safe, conservative weight for the user's level, gender and body weight.
            - Vary the workouts within the plan (exercises, sets or reps), unless the user asks otherwise.
            
            Response:
            - Set status to PLANNED. Leave rpe and userFeedback null.
            - Summarize the proposed plan or changes briefly in the "message" field.
            - Always use Polish.
            - If there is not enough data for analysis, put one observation in "analysis" saying so.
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

    public PlanLlmProposition generatePlan(PlanUsersPreferencesRequest request, LocalDate planStartDate){
        String userMessage = "Create a workout plan.\nUser's preferences: " + jsonMapper.writeValueAsString(request) +"\nUser's profile: " + jsonMapper.writeValueAsString(buildPlanUsersData(request.equipment())) + "\nToday's date: " + LocalDate.now() + "\nPlan start date: " + planStartDate;
        return chatClient.prompt().system(PROMPT).user(userMessage).call().entity(PlanLlmProposition.class);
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
        List<ExerciseResponse> availableExercises = exerciseRepository.findByEquipmentInAndAdvancementLevelIn(getAllowedEquipment(equipment), user.getAdvancementLevel().getAllowedLevels())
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

    private List<Equipment> getAllowedEquipment(Equipment equipment) {
        return switch (equipment) {
            case NONE -> List.of(Equipment.NONE);
            case BASIC -> List.of(Equipment.NONE, Equipment.BASIC);
            case GYM -> List.of(Equipment.NONE, Equipment.BASIC, Equipment.GYM);
        };
    }
}

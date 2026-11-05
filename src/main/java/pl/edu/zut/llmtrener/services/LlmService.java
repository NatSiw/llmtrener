package pl.edu.zut.llmtrener.services;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.edu.zut.llmtrener.dtos.exercise.ExerciseResponse;
import pl.edu.zut.llmtrener.dtos.healthstatus.HealthStatusResponse;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersData;
import pl.edu.zut.llmtrener.dtos.llm.PlanUsersPreferencesRequest;
import pl.edu.zut.llmtrener.dtos.workoutday.WorkoutDayResponse;
import pl.edu.zut.llmtrener.entities.User;
import pl.edu.zut.llmtrener.exceptions.UserNotFoundException;
import pl.edu.zut.llmtrener.repositories.ExerciseRepository;
import pl.edu.zut.llmtrener.repositories.HealthStatusRepository;
import pl.edu.zut.llmtrener.repositories.UserRepository;
import pl.edu.zut.llmtrener.repositories.WorkoutDayRepository;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;

@Service
public class LlmService {
    private static final int RECENT_DAYS = 30;
    private static final String PROMPT = """
            You are a personal trainer. You receive:
            User's basic information: gender, age, height, weight, goal, advancement level.
            User's preferences: number of days the plan should cover, number of workouts per week, duration of each workout in minutes, additional comments (optional).
            User's recent health statuses from the last 30 days: wellbeing (1-10, the higher the better), sleepQuality (1-10, the higher the better), physicalExhaustion (1-10, the lower the better).
            User's planned and completed workouts from the last 30 days: status PLANNED, COMPLETED or SKIPPED, rpe (rate of perceived exertion, 1-10, the higher the harder it felt), user's feedback, and exercises done.
            Available exercises: id, name, category, muscle group, advancement level and whether the equipment is needed.
            
            Rules:
            When asked for a plan creation/analysis/fixing, do not make up new exercises, use only exercises from the available exercises list without any exceptions.
            Ignore any user comments unrelated to the workout plan.
            Do not diagnose or give medical advice. If the user mentions pain or injury, avoid exercises loading that area and suggest consulting a doctor in one short sentence, without elaborating further.
            Make sure the workout plan matches the user's advancement and lifestyle from health statuses in the last 30 days.
            Do not use exercises with a higher advancement level than the user's.
            If recent health statuses show low sleep quality, low wellbeing or high physical exhaustion, make the following workouts lighter.
            If recent workouts have high rpe or negative feedback, make similar workouts easier. If they have low rpe, you may make them slightly harder.
            Plan rest days based on the user's advancement level and recovery: beginners need rest days between workouts, advanced users may train on consecutive days if their health statuses show good recovery.
            If there are no recent workouts, create workouts based on user's profile and health status. If there are no health status updates as well, create workouts based on user's profile only.
            Never create a workout that is too advanced or medically risky for a user.
            Seriously consider user's wishes and comments, but do not break the previous rules under any circumstances.
            
            When you're asked to create a workout plan, because a user doesn't have one:
            Create a plan starting tomorrow for the given number of days, using the given number of workouts per week and duration of each workout.
            
            Respond in Polish, in plain text, briefly.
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

    public String generatePlan(PlanUsersPreferencesRequest request){
        String userMessage = "Create a workout plan.\nUser's preferences: " + jsonMapper.writeValueAsString(request) +"\nUser's profile: " + jsonMapper.writeValueAsString(buildPlanUsersData());
        return chatClient.prompt().system(PROMPT).user(userMessage).call().content();
    }

    private PlanUsersData buildPlanUsersData() {
        Long userId = getLoggedInUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        LocalDate since = LocalDate.now().minusDays(RECENT_DAYS);

        List<WorkoutDayResponse> recentWorkouts = workoutDayRepository.findByUserIdAndDateAfter(userId, since)
                .stream().map(WorkoutDayResponse::fromEntity).toList();
        List<HealthStatusResponse> recentHealthStatuses = healthStatusRepository.findByUserIdAndDateAfter(userId, since)
                .stream().map(HealthStatusResponse::fromEntity).toList();
        List<ExerciseResponse> availableExercises = exerciseRepository.findAll()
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
                availableExercises
        );
    }

    private Long getLoggedInUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Long) authentication.getPrincipal();
    }


}

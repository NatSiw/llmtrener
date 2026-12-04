package pl.edu.zut.llmtrener.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pl.edu.zut.llmtrener.entities.enums.WorkoutStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "workout_days", uniqueConstraints = {
        @UniqueConstraint(name = "uk_workout_day_user_date", columnNames = {"user_id", "date"})
})
public class WorkoutDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkoutStatus status;

    private Integer rpe;
    private String userFeedback;

    @OneToMany(mappedBy = "workoutDay", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkoutExercise> exercises = new ArrayList<>();

    public WorkoutDay() {}

    public WorkoutDay(User user, LocalDate date, String name, WorkoutStatus status, Integer rpe, String userFeedback) {
        this.user = user;
        this.date = date;
        this.name = name;
        this.status = status;
        this.rpe = rpe;
        this.userFeedback = userFeedback;
    }

    public long getEstimatedKcal() {
        double kcal = exercises.stream()
                .mapToDouble(e -> e.getExercise().getMet() * user.getWeight() * e.getEstimatedMinutes() / 60.0)
                .sum();
        return Math.round(kcal);
    }
}

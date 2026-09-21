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
    private WorkoutStatus status = WorkoutStatus.PLANNED;

    private Integer rpe;
    private String userFeedback;

    @OneToMany(mappedBy = "workoutDay", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkoutExercise> exercises = new ArrayList<>();

    public WorkoutDay() {}

    public WorkoutDay(User user, LocalDate date, String name, WorkoutStatus status, Integer rpe, String userFeedback) {
        this.user = user;
        this.date = date;
        this.name = name;
        this.status = status != null ? status : WorkoutStatus.PLANNED;
        this.rpe = rpe;
        this.userFeedback = userFeedback;
    }
}

package pl.edu.zut.llmtrener.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "workout_exercises")
public class WorkoutExercise {

    private static final int SECONDS_PER_REP = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "workout_day_id", nullable = false)
    private WorkoutDay workoutDay;

    @ManyToOne(optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    private Integer sets;
    private Integer reps;

    @Column(nullable = false)
    private Double weightKg;

    private Integer durationMinutes;

    public WorkoutExercise() {}

    public WorkoutExercise(WorkoutDay workoutDay, Exercise exercise, Integer sets, Integer reps, Double weightKg, Integer durationMinutes) {
        this.workoutDay = workoutDay;
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
        this.weightKg = weightKg;
        this.durationMinutes = durationMinutes;
    }

    public double getEstimatedMinutes() {
        int setsCount = sets != null ? sets : 1;
        if (durationMinutes != null) {
            return setsCount * durationMinutes;
        }
        if (reps != null) {
            return setsCount * reps * SECONDS_PER_REP / 60.0;
        }
        return 0;
    }
}

package pl.edu.zut.llmtrener.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pl.edu.zut.llmtrener.entities.enums.AdvancementLevel;
import pl.edu.zut.llmtrener.entities.enums.ExerciseCategory;
import pl.edu.zut.llmtrener.entities.enums.MuscleGroup;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "exercises")
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExerciseCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MuscleGroup muscleGroup;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdvancementLevel advancementLevel;

    @Column(nullable = false)
    private Double met;

    @Column(nullable = false)
    private boolean equipmentNeeded;

    @OneToMany(mappedBy = "exercise", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<WorkoutExercise> workoutExercises = new ArrayList<>();

    public Exercise() {}

    public Exercise(String name, String description, ExerciseCategory category, MuscleGroup muscleGroup, AdvancementLevel advancementLevel, Double met, boolean equipmentNeeded) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.muscleGroup = muscleGroup;
        this.advancementLevel = advancementLevel;
        this.met = met;
        this.equipmentNeeded = equipmentNeeded;
    }
}

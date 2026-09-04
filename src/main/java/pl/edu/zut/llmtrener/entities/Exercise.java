package pl.edu.zut.llmtrener.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class Exercise {

    @Id
    @GeneratedValue
    private long id;

    String name;
    String description;
    String category;
    String muscleGroup;
    String advancementLevel;
    float MET;
    boolean equipmentNeeded;

    //for data initializer
    public Exercise(String name, String description, String category, String muscleGroup, String advancementLevel, float MET, boolean equipmentNeeded) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.muscleGroup = muscleGroup;
        this.advancementLevel = advancementLevel;
        this.MET = MET;
        this.equipmentNeeded = equipmentNeeded;
    }

    public Exercise() {}


}

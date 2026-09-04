package pl.edu.zut.llmtrener.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Entity
public class HealthStatus {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    User user;
    LocalDate date;
    int wellbeing;
    int sleepQuality;
    int physicalExhaustion;

    public HealthStatus(User user, LocalDate date, int wellbeing, int sleepQuality, int physicalExhaustion) {
        this.user = user;
        this.date = date;
        this.wellbeing = wellbeing;
        this.sleepQuality = sleepQuality;
        this.physicalExhaustion = physicalExhaustion;
    }

    public HealthStatus() {}

}

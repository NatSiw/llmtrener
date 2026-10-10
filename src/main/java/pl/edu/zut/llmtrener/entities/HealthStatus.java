package pl.edu.zut.llmtrener.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Entity
@Table(name = "health_statuses", uniqueConstraints = {
        @UniqueConstraint(name = "uk_health_status_user_date", columnNames = {"user_id", "date"})
})
public class HealthStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Integer wellbeing;

    @Column(nullable = false)
    private Integer sleepQuality;

    @Column(nullable = false)
    private Integer physicalExhaustion;

    public HealthStatus() {}

    public HealthStatus(User user, LocalDate date, Integer wellbeing, Integer sleepQuality, Integer physicalExhaustion) {
        this.user = user;
        this.date = date;
        this.wellbeing = wellbeing;
        this.sleepQuality = sleepQuality;
        this.physicalExhaustion = physicalExhaustion;
    }
}

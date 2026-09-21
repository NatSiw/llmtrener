package pl.edu.zut.llmtrener.dtos.healthstatus;

import pl.edu.zut.llmtrener.entities.HealthStatus;

import java.time.LocalDate;

public record HealthStatusResponse(
        Long id,
        Long userId,
        LocalDate date,
        Integer wellbeing,
        Integer sleepQuality,
        Integer physicalExhaustion
) {
    public static HealthStatusResponse fromEntity(HealthStatus healthStatus) {
        return new HealthStatusResponse(
                healthStatus.getId(),
                healthStatus.getUser() != null ? healthStatus.getUser().getId() : null,
                healthStatus.getDate(),
                healthStatus.getWellbeing(),
                healthStatus.getSleepQuality(),
                healthStatus.getPhysicalExhaustion()
        );
    }
}

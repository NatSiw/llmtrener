package pl.edu.zut.llmtrener.entities.enums;

import java.util.List;

public enum AdvancementLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED;

    public List<AdvancementLevel> getAllowedLevels() {
        return switch (this) {
            case BEGINNER -> List.of(BEGINNER);
            case INTERMEDIATE -> List.of(BEGINNER, INTERMEDIATE);
            case ADVANCED -> List.of(BEGINNER, INTERMEDIATE, ADVANCED);
        };
    }
}
package pl.edu.zut.llmtrener.entities.enums;

import java.util.List;

public enum Equipment {
    NONE,
    BASIC,
    GYM;
    public List<Equipment> getAllowedEquipment() {
        return switch (this) {
            case NONE -> List.of(NONE);
            case BASIC -> List.of(NONE, BASIC);
            case GYM -> List.of(NONE, BASIC, GYM);
        };
    }
}

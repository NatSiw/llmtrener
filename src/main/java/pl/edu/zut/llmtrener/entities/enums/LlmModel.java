package pl.edu.zut.llmtrener.entities.enums;

public enum LlmModel {
    GEMINI_3_8_FLASH("gemini-3.8-flash"),
    GEMINI_3_7_FLASH("gemini-3.7-flash"),
    GEMINI_3_6_FLASH("gemini-3.6-flash"),
    GEMINI_3_5_FLASH("gemini-3.5-flash"),
    GEMINI_3_5_FLASH_LITE("gemini-3.5-flash-lite"),
    GEMINI_3_1_FLASH_LITE("gemini-3.1-flash-lite");

    private final String modelName;

    LlmModel(String modelName) {
        this.modelName = modelName;
    }

    public String getModelName() {
        return modelName;
    }
}

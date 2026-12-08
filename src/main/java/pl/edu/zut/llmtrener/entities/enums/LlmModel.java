package pl.edu.zut.llmtrener.entities.enums;

public enum LlmModel {
    GEMINI_3_6_FLASH("gemini-3.6-flash");

    private final String modelName;

    LlmModel(String modelName) {
        this.modelName = modelName;
    }

    public String getModelName() {
        return modelName;
    }
}

package medialearnhub.model;

public enum MediaType {
    VIDEO,
    AUDIO,
    IMAGE;

    public static MediaType fromString(String value) {
        for (MediaType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown media type: " + value);
    }
}

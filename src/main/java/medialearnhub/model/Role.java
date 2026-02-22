package medialearnhub.model;

public enum Role {
    VIEWER,
    CREATOR,
    ADMIN;

    public static Role fromString(String value) {
        for (Role role : values()) {
            if (role.name().equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }
}

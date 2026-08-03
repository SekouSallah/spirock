package dev.sekousow.spirockcommons.enums;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public enum AuthType {

    NONE("none", "No authentication"),
    BASIC("basic", "HTTP Basic Authentication (username/password)"),
    JWT("jwt", "JWT Bearer Token"),
    OIDC("oidc", "OpenID Connect / Keycloak (client credentials flow)"),
    API_KEY("api-key", "API Key via header"),
    CUSTOM_HEADERS("custom-headers", "Custom HTTP headers for authentication");

    private final String cliValue;
    private final String description;

    AuthType(String cliValue, String description) {
        this.cliValue = cliValue;
        this.description = description;
    }

    public String getCliValue() {
        return cliValue;
    }

    public String getDescription() {
        return description;
    }

    public static AuthType fromCli(String value) {
        if (value == null || value.isBlank()) {
            return NONE;
        }
        for (AuthType type : values()) {
            if (type.cliValue.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException(
            "Unknown auth type: '%s'. Valid values: none, basic, jwt, oidc, api-key, custom-headers".formatted(value)
        );
    }
}

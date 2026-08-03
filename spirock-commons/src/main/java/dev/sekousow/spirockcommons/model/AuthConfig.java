package dev.sekousow.spirockcommons.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.sekousow.spirockcommons.enums.AuthType;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthConfig(
    AuthType type,
    String username,
    String password,
    String jwtToken,
    String keycloakUrl,
    String keycloakRealm,
    String keycloakClientId,
    String keycloakClientSecret,
    String apiKey,
    String apiKeyHeader,
    Map<String, String> customHeaders
) {

    public AuthConfig {
        type = Optional.ofNullable(type).orElse(AuthType.NONE);
        keycloakRealm = Optional.ofNullable(keycloakRealm).orElse("master");
        apiKeyHeader = Optional.ofNullable(apiKeyHeader).orElse("X-API-Key");
        customHeaders = customHeaders != null ? Collections.unmodifiableMap(customHeaders) : Collections.emptyMap();
    }

    public static AuthConfig none() {
        return new AuthConfig(AuthType.NONE, null, null, null, null, "master", null, null, null, "X-API-Key", Collections.emptyMap());
    }

    public boolean requiresAuthentication() {
        return type != AuthType.NONE;
    }

    public boolean isOidc() {
        return type == AuthType.OIDC;
    }

    public boolean isBasic() {
        return type == AuthType.BASIC;
    }

    public boolean isJwt() {
        return type == AuthType.JWT;
    }

    public boolean isApiKey() {
        return type == AuthType.API_KEY;
    }

    public boolean isCustomHeaders() {
        return type == AuthType.CUSTOM_HEADERS;
    }
}

package dev.sekousow.spirock.auth.impl;

import dev.sekousow.spirock.auth.AuthenticationStrategy;
import dev.sekousow.spirockcommons.exception.AuthenticationException;
import dev.sekousow.spirockcommons.model.AuthConfig;

import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class JwtAuthStrategy implements AuthenticationStrategy {

    private final AuthConfig config;

    public JwtAuthStrategy(AuthConfig config) {
        this.config = config;
        validate();
    }

    private void validate() {
        if (config.jwtToken() == null || config.jwtToken().isBlank()) {
            throw new AuthenticationException("JWT Auth requires --jwt-token to be specified");
        }
    }

    @Override
    public Map<String, String> resolveHeaders() {
        var token = config.jwtToken().startsWith("Bearer ")
                ? config.jwtToken()
                : "Bearer " + config.jwtToken();
        return Map.of("Authorization", token);
    }

    @Override
    public String describe() {
        var token = config.jwtToken();
        var preview = token != null && token.length() > 20
                ? token.substring(0, 20) + "..."
                : token;
        return "JWT Bearer (token: %s)".formatted(preview);
    }
}

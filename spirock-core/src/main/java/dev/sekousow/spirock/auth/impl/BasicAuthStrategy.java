package dev.sekousow.spirock.auth.impl;

import dev.sekousow.spirock.auth.AuthenticationStrategy;
import dev.sekousow.spirockcommons.exception.AuthenticationException;
import dev.sekousow.spirockcommons.model.AuthConfig;

import java.util.Base64;
import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class BasicAuthStrategy implements AuthenticationStrategy {

    private final AuthConfig config;

    public BasicAuthStrategy(AuthConfig config) {
        this.config = config;
        validate();
    }

    private void validate() {
        if (config.username() == null || config.username().isBlank()) {
            throw new AuthenticationException("Basic Auth requires --username to be specified");
        }
        if (config.password() == null || config.password().isBlank()) {
            throw new AuthenticationException("Basic Auth requires --password to be specified");
        }
    }

    @Override
    public Map<String, String> resolveHeaders() {
        var credentials = config.username() + ":" + config.password();
        var encoded = Base64.getEncoder().encodeToString(credentials.getBytes());
        return Map.of("Authorization", "Basic " + encoded);
    }

    @Override
    public String describe() {
        return "Basic Auth (user: %s)".formatted(config.username());
    }
}

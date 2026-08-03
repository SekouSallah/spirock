package dev.sekousow.spirock.auth.impl;

import dev.sekousow.spirock.auth.AuthenticationStrategy;
import dev.sekousow.spirockcommons.exception.AuthenticationException;
import dev.sekousow.spirockcommons.model.AuthConfig;

import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class ApiKeyAuthStrategy implements AuthenticationStrategy {

    private final AuthConfig config;

    public ApiKeyAuthStrategy(AuthConfig config) {
        this.config = config;
        validate();
    }

    private void validate() {
        if (config.apiKey() == null || config.apiKey().isBlank()) {
            throw new AuthenticationException("API Key Auth requires --api-key to be specified");
        }
    }

    @Override
    public Map<String, String> resolveHeaders() {
        var header = config.apiKeyHeader() != null
                ? config.apiKeyHeader()
                : "X-API-Key";
        return Map.of(header, config.apiKey());
    }

    @Override
    public String describe() {
        return "API Key (header: %s)".formatted(config.apiKeyHeader());
    }
}

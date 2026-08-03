package dev.sekousow.spirock.auth.impl;

import dev.sekousow.spirock.auth.AuthenticationStrategy;
import dev.sekousow.spirockcommons.exception.AuthenticationException;
import dev.sekousow.spirockcommons.model.AuthConfig;

import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class CustomHeadersAuthStrategy implements AuthenticationStrategy {

    private final AuthConfig config;

    public CustomHeadersAuthStrategy(AuthConfig config) {
        this.config = config;
        validate();
    }

    private void validate() {
        if (config.customHeaders() == null || config.customHeaders().isEmpty()) {
            throw new AuthenticationException(
                    "Custom Headers Auth requires at least one --custom-header 'Name=Value' to be specified"
            );
        }
    }

    @Override
    public Map<String, String> resolveHeaders() {
        return Map.copyOf(config.customHeaders());
    }

    @Override
    public String describe() {
        return "Custom Headers (%d headers configured)".formatted(config.customHeaders().size());
    }
}

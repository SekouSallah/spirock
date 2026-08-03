package dev.sekousow.spirock.auth;

import dev.sekousow.spirock.auth.impl.*;
import dev.sekousow.spirockcommons.exception.SpiRockException;
import dev.sekousow.spirockcommons.model.AuthConfig;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Factory for creating {@link AuthenticationStrategy} instances based on {@link AuthConfig}.
 * Implements the Factory Method Pattern.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class AuthStrategyFactory {

    public AuthenticationStrategy create(AuthConfig config) {
        if (config == null || !config.requiresAuthentication()) {
            return NoAuthStrategy.INSTANCE;
        }

        return switch (config.type()) {
            case NONE -> NoAuthStrategy.INSTANCE;
            case BASIC -> new BasicAuthStrategy(config);
            case JWT -> new JwtAuthStrategy(config);
            case OIDC -> new OidcAuthStrategy(config);
            case API_KEY -> new ApiKeyAuthStrategy(config);
            case CUSTOM_HEADERS -> new CustomHeadersAuthStrategy(config);
        };
    }
}

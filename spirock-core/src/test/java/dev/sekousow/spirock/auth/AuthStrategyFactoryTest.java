package dev.sekousow.spirock.auth;

import dev.sekousow.spirock.auth.impl.*;
import dev.sekousow.spirockcommons.enums.AuthType;
import dev.sekousow.spirockcommons.model.AuthConfig;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthStrategyFactoryTest {

    private final AuthStrategyFactory factory = new AuthStrategyFactory();

    @Test
    void shouldReturnNoAuthStrategyWhenNone() {
        var config = AuthConfig.none();
        var strategy = factory.create(config);
        assertThat(strategy).isInstanceOf(NoAuthStrategy.class);
    }

    @Test
    void shouldReturnBasicAuthStrategy() {
        var config = new AuthConfig(AuthType.BASIC, "user", "pass", null, null, null, null, null, null, null, null);
        var strategy = factory.create(config);
        assertThat(strategy).isInstanceOf(BasicAuthStrategy.class);
    }

    @Test
    void shouldReturnJwtAuthStrategy() {
        var config = new AuthConfig(AuthType.JWT, null, null, "token123", null, null, null, null, null, null, null);
        var strategy = factory.create(config);
        assertThat(strategy).isInstanceOf(JwtAuthStrategy.class);
    }
}

package dev.sekousow.spirock.auth.impl;

import dev.sekousow.spirockcommons.enums.AuthType;
import dev.sekousow.spirockcommons.exception.AuthenticationException;
import dev.sekousow.spirockcommons.model.AuthConfig;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BasicAuthStrategyTest {

    @Test
    void shouldResolveBasicAuthHeaders() {
        var config = new AuthConfig(AuthType.BASIC, "admin", "secret", null, null, null, null, null, null, null, null);
        var strategy = new BasicAuthStrategy(config);
        
        var headers = strategy.resolveHeaders();
        
        assertThat(headers).containsKey("Authorization");
        var expectedBase64 = Base64.getEncoder().encodeToString("admin:secret".getBytes());
        assertThat(headers.get("Authorization")).isEqualTo("Basic " + expectedBase64);
    }

    @Test
    void shouldThrowExceptionWhenUsernameMissing() {
        var config = new AuthConfig(AuthType.BASIC, null, "secret", null, null, null, null, null, null, null, null);
        
        assertThatThrownBy(() -> new BasicAuthStrategy(config))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("--username");
    }
}

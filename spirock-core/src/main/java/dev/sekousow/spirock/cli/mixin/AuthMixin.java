package dev.sekousow.spirock.cli.mixin;

import dev.sekousow.spirockcommons.enums.AuthType;
import dev.sekousow.spirockcommons.model.AuthConfig;
import picocli.CommandLine.Option;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class AuthMixin {

    @Option(
            names = {"--auth-type"},
            description = "Authentication type: none, basic, jwt, oidc, api-key, custom-headers (default: none)",
            defaultValue = "none",
            paramLabel = "<type>"
    )
    private String authType;

    @Option(names = {"--username"}, description = "Basic Auth username", paramLabel = "<username>")
    private String username;

    @Option(names = {"--password"}, description = "Basic Auth password", paramLabel = "<password>")
    private String password;

    @Option(names = {"--jwt-token"}, description = "JWT Bearer token", paramLabel = "<token>")
    private String jwtToken;

    @Option(names = {"--keycloak-url"}, description = "Keycloak server URL", paramLabel = "<url>")
    private String keycloakUrl;

    @Option(
            names = {"--keycloak-realm"},
            description = "Keycloak realm (default: master)",
            defaultValue = "master",
            paramLabel = "<realm>"
    )
    private String keycloakRealm;

    @Option(names = {"--keycloak-client-id"}, description = "Keycloak client ID", paramLabel = "<client_id>")
    private String keycloakClientId;

    @Option(names = {"--keycloak-client-secret"}, description = "Keycloak client secret", paramLabel = "<secret>")
    private String keycloakClientSecret;

    @Option(names = {"--api-key"}, description = "API Key value", paramLabel = "<key>")
    private String apiKey;

    @Option(
            names = {"--api-key-header"},
            description = "API Key header name (default: X-API-Key)",
            defaultValue = "X-API-Key",
            paramLabel = "<header>"
    )
    private String apiKeyHeader;

    @Option(
            names = {"--custom-header"},
            description = "Custom authentication header in format 'Name=Value' (repeatable)",
            paramLabel = "<Name=Value>"
    )
    private List<String> customHeaders;

    public AuthConfig toAuthConfig() {
        var type = AuthType.fromCli(authType);
        var parsedCustomHeaders = parseCustomHeaders();

        return new AuthConfig(
                type,
                username,
                password,
                jwtToken,
                keycloakUrl,
                keycloakRealm,
                keycloakClientId,
                keycloakClientSecret,
                apiKey,
                apiKeyHeader,
                parsedCustomHeaders
        );
    }

    private Map<String, String> parseCustomHeaders() {
        if (customHeaders == null || customHeaders.isEmpty()) {
            return Map.of();
        }
        var result = new HashMap<String, String>();
        for (var header : customHeaders) {
            var idx = header.indexOf('=');
            if (idx <= 0) {
                throw new IllegalArgumentException(
                        "Invalid custom header format '%s'. Expected 'Name=Value'".formatted(header)
                );
            }
            result.put(header.substring(0, idx).trim(), header.substring(idx + 1).trim());
        }
        return Map.copyOf(result);
    }
}

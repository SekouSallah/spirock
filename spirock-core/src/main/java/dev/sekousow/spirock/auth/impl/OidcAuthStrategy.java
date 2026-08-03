package dev.sekousow.spirock.auth.impl;

import dev.sekousow.spirock.auth.AuthenticationStrategy;
import dev.sekousow.spirockcommons.exception.AuthenticationException;
import dev.sekousow.spirockcommons.model.AuthConfig;
import dev.sekousow.spirockcommons.util.BannerPrinter;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

/**
 * OIDC (OpenID Connect) authentication strategy using client_credentials flow.
 * Automatically fetches and refreshes the access token from Keycloak.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class OidcAuthStrategy implements AuthenticationStrategy {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("\"access_token\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern EXPIRES_PATTERN = Pattern.compile("\"expires_in\"\\s*:\\s*(\\d+)");

    private final AuthConfig config;
    private final HttpClient httpClient;
    private final AtomicReference<String> cachedToken = new AtomicReference<>();
    private volatile Instant tokenExpiresAt = Instant.EPOCH;

    public OidcAuthStrategy(AuthConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        validate();
    }

    private void validate() {
        if (config.keycloakUrl() == null || config.keycloakUrl().isBlank()) {
            throw new AuthenticationException("OIDC Auth requires --keycloak-url to be specified");
        }
        if (config.keycloakClientId() == null || config.keycloakClientId().isBlank()) {
            throw new AuthenticationException("OIDC Auth requires --keycloak-client-id to be specified");
        }
        if (config.keycloakClientSecret() == null || config.keycloakClientSecret().isBlank()) {
            throw new AuthenticationException("OIDC Auth requires --keycloak-client-secret to be specified");
        }
    }

    @Override
    public Map<String, String> resolveHeaders() {
        if (isTokenExpired()) {
            fetchToken();
        }
        return Map.of("Authorization", "Bearer " + cachedToken.get());
    }

    @Override
    public void refresh() {
        fetchToken();
    }

    @Override
    public String describe() {
        return "OIDC / Keycloak (realm: %s, client: %s)".formatted(
                config.keycloakRealm(), config.keycloakClientId()
        );
    }

    private boolean isTokenExpired() {
        return cachedToken.get() == null || Instant.now().isAfter(tokenExpiresAt.minusSeconds(30));
    }

    private synchronized void fetchToken() {
        if (!isTokenExpired()) return; // double-checked locking

        var tokenUrl = buildTokenUrl();
        var requestBody = buildRequestBody();

        BannerPrinter.printInfo("Fetching OIDC token from: " + tokenUrl);

        try {
            var request = HttpRequest.newBuilder()
                    .uri(URI.create(tokenUrl))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(15))
                    .build();

            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new AuthenticationException(
                        "OIDC token fetch failed (HTTP %d): %s", response.statusCode(), response.body()
                );
            }

            var body = response.body();
            var tokenMatcher = TOKEN_PATTERN.matcher(body);
            if (!tokenMatcher.find()) {
                throw new AuthenticationException("Could not extract access_token from OIDC response");
            }

            cachedToken.set(tokenMatcher.group(1));

            var expiresMatcher = EXPIRES_PATTERN.matcher(body);
            var expiresIn = expiresMatcher.find() ? Long.parseLong(expiresMatcher.group(1)) : 300L;
            tokenExpiresAt = Instant.now().plusSeconds(expiresIn);

            BannerPrinter.printSuccess("OIDC token acquired (expires in %ds)".formatted(expiresIn));

        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            throw new AuthenticationException("Failed to fetch OIDC token: %s", e.getMessage());
        }
    }

    private String buildTokenUrl() {
        var baseUrl = config.keycloakUrl().replaceAll("/$", "");
        return "%s/realms/%s/protocol/openid-connect/token".formatted(baseUrl, config.keycloakRealm());
    }

    private String buildRequestBody() {
        return "grant_type=client_credentials" +
                "&client_id=" + URLEncoder.encode(config.keycloakClientId(), StandardCharsets.UTF_8) +
                "&client_secret=" + URLEncoder.encode(config.keycloakClientSecret(), StandardCharsets.UTF_8);
    }
}

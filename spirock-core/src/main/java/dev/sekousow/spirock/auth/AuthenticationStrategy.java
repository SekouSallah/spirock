package dev.sekousow.spirock.auth;

import java.net.http.HttpRequest;
import java.util.Map;

/**
 * Strategy interface for authentication mechanisms.
 * Each implementation handles a specific authentication type.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public interface AuthenticationStrategy {

    /**
     * Resolves and returns the authentication headers to inject in every HTTP request.
     *
     * @return immutable map of header name → header value
     */
    Map<String, String> resolveHeaders();

    /**
     * Refreshes authentication credentials if needed (e.g. expired OIDC token).
     * Default implementation does nothing.
     */
    default void refresh() {
    }

    /**
     * Returns a human-readable description of this auth strategy.
     */
    String describe();
}

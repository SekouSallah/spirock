package dev.sekousow.spirockcommons.model;

import java.time.Instant;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public record RequestResult(
    String endpointName,
    String url,
    String method,
    int statusCode,
    long responseTimeMs,
    long responseBodyBytes,
    long requestBodyBytes,
    boolean success,
    String errorMessage,
    Instant timestamp
) {

    public static RequestResult success(
        String endpointName,
        String url,
        String method,
        int statusCode,
        long responseTimeMs,
        long responseBodyBytes,
        long requestBodyBytes
    ) {
        return new RequestResult(
            endpointName, url, method, statusCode, responseTimeMs,
            responseBodyBytes, requestBodyBytes, true, null, Instant.now()
        );
    }

    public static RequestResult failure(
        String endpointName,
        String url,
        String method,
        long responseTimeMs,
        String errorMessage
    ) {
        return new RequestResult(
            endpointName, url, method, 0, responseTimeMs,
            0, 0, false, errorMessage, Instant.now()
        );
    }

    public boolean isClientError() {
        return statusCode >= 400 && statusCode < 500;
    }

    public boolean isServerError() {
        return statusCode >= 500;
    }
}

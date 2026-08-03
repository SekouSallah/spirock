package dev.sekousow.spirock.executors;

import dev.sekousow.spirock.auth.AuthenticationStrategy;
import dev.sekousow.spirockcommons.model.EndpointConfig;
import dev.sekousow.spirockcommons.model.RequestResult;
import jakarta.enterprise.context.ApplicationScoped;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.StringJoiner;

/**
 * Executes individual HTTP requests against API endpoints.
 * Uses Java 21 built-in HttpClient with Virtual Threads support.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class HttpRequestExecutor {

    private final HttpClient httpClient;

    public HttpRequestExecutor() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public RequestResult execute(
            String baseUrl,
            EndpointConfig endpoint,
            AuthenticationStrategy auth,
            int thinkTimeMs
    ) {
        var url = buildUrl(baseUrl, endpoint);

        try {
            if (thinkTimeMs > 0) {
                Thread.sleep(thinkTimeMs);
            }

            var requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60));

            // Apply auth headers
            auth.resolveHeaders().forEach(requestBuilder::header);

            // Apply endpoint-specific headers
            endpoint.headers().forEach(requestBuilder::header);

            // Set Content-Type for body requests
            if (endpoint.hasBody()) {
                requestBuilder.header("Content-Type", "application/json");
            }

            // Set HTTP method and body
            applyMethod(requestBuilder, endpoint);

            var httpRequest = requestBuilder.build();
            var startTime = Instant.now();
            var response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            var elapsed = Duration.between(startTime, Instant.now()).toMillis();

            var responseBody = response.body() != null ? response.body() : "";
            var requestBodySize = endpoint.hasBody() ? endpoint.body().getBytes().length : 0L;

            return RequestResult.success(
                    endpoint.name(),
                    url,
                    endpoint.method().name(),
                    response.statusCode(),
                    elapsed,
                    responseBody.getBytes().length,
                    requestBodySize
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return RequestResult.failure(endpoint.name(), url, endpoint.method().name(), 0, "Interrupted");
        } catch (Exception e) {
            return RequestResult.failure(endpoint.name(), url, endpoint.method().name(), -1, e.getMessage());
        }
    }

    private void applyMethod(HttpRequest.Builder builder, EndpointConfig endpoint) {
        var bodyPublisher = endpoint.hasBody()
                ? HttpRequest.BodyPublishers.ofString(endpoint.body())
                : HttpRequest.BodyPublishers.noBody();

        switch (endpoint.method()) {
            case GET -> builder.GET();
            case POST -> builder.POST(HttpRequest.BodyPublishers.ofString(
                    endpoint.hasBody() ? endpoint.body() : "{}"));
            case PUT -> builder.PUT(HttpRequest.BodyPublishers.ofString(
                    endpoint.hasBody() ? endpoint.body() : "{}"));
            case DELETE -> builder.DELETE();
            case PATCH -> builder.method("PATCH", bodyPublisher);
            case HEAD -> builder.method("HEAD", HttpRequest.BodyPublishers.noBody());
            case OPTIONS -> builder.method("OPTIONS", HttpRequest.BodyPublishers.noBody());
        }
    }

    private String buildUrl(String baseUrl, EndpointConfig endpoint) {
        var base = baseUrl.replaceAll("/$", "");
        var path = endpoint.path().startsWith("/") ? endpoint.path() : "/" + endpoint.path();

        if (!endpoint.hasQueryParams()) {
            return base + path;
        }

        var queryString = new StringJoiner("&");
        endpoint.queryParams().forEach((k, v) -> queryString.add(k + "=" + v));
        return base + path + "?" + queryString;
    }
}

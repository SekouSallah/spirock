package dev.sekousow.spirockcommons.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.sekousow.spirockcommons.enums.HttpMethod;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EndpointConfig(
    String path,
    HttpMethod method,
    Map<String, String> headers,
    Map<String, String> queryParams,
    String body,
    String name
) {

    public EndpointConfig {
        method = Optional.ofNullable(method).orElse(HttpMethod.GET);
        headers = headers != null ? Collections.unmodifiableMap(headers) : Collections.emptyMap();
        queryParams = queryParams != null ? Collections.unmodifiableMap(queryParams) : Collections.emptyMap();
        path = Optional.ofNullable(path).orElse("/");
        name = Optional.ofNullable(name).orElse(method + " " + path);
    }

    public static EndpointConfig ofGet(String path) {
        return new EndpointConfig(path, HttpMethod.GET, Collections.emptyMap(), Collections.emptyMap(), null, "GET " + path);
    }

    public boolean hasBody() {
        return body != null && !body.isBlank();
    }

    public boolean hasQueryParams() {
        return !queryParams.isEmpty();
    }
}

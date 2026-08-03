package dev.sekousow.spirock.cli.mixin;

import dev.sekousow.spirockcommons.enums.HttpMethod;
import dev.sekousow.spirockcommons.model.EndpointConfig;
import picocli.CommandLine.Option;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class EndpointMixin {

    @Option(
            names = {"--endpoint"},
            description = "Endpoint path to test, e.g. /api/users (repeatable)",
            paramLabel = "<path>"
    )
    private List<String> endpointPaths;

    @Option(
            names = {"--method"},
            description = "HTTP method: GET, POST, PUT, DELETE, PATCH (default: GET)",
            defaultValue = "GET",
            paramLabel = "<method>"
    )
    private String method;

    @Option(
            names = {"--body"},
            description = "Request body (JSON string for POST/PUT/PATCH)",
            paramLabel = "<json>"
    )
    private String body;

    @Option(
            names = {"--header"},
            description = "Request header in format 'Name=Value' (repeatable)",
            paramLabel = "<Name=Value>"
    )
    private List<String> headers;

    @Option(
            names = {"--query"},
            description = "Query parameter in format 'key=value' (repeatable)",
            paramLabel = "<key=value>"
    )
    private List<String> queryParams;

    public List<EndpointConfig> toEndpointConfigs() {
        var parsedHeaders = parseKeyValuePairs(headers);
        var parsedQuery = parseKeyValuePairs(queryParams);
        var httpMethod = HttpMethod.fromString(method);

        if (endpointPaths == null || endpointPaths.isEmpty()) {
            return List.of(new EndpointConfig("/", httpMethod, parsedHeaders, parsedQuery, body, httpMethod + " /"));
        }

        return endpointPaths.stream()
                .map(path -> new EndpointConfig(path, httpMethod, parsedHeaders, parsedQuery, body, httpMethod + " " + path))
                .toList();
    }

    private Map<String, String> parseKeyValuePairs(List<String> pairs) {
        if (pairs == null || pairs.isEmpty()) return Map.of();
        var result = new HashMap<String, String>();
        for (var pair : pairs) {
            var idx = pair.indexOf('=');
            if (idx <= 0) {
                throw new IllegalArgumentException("Invalid format '%s'. Expected 'key=value'".formatted(pair));
            }
            result.put(pair.substring(0, idx).trim(), pair.substring(idx + 1).trim());
        }
        return Map.copyOf(result);
    }
}

package dev.sekousow.spirockcommons.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.sekousow.spirockcommons.enums.TestType;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TestRequest(
    String baseUrl,
    TestType testType,
    AuthConfig authConfig,
    List<EndpointConfig> endpoints,
    int virtualUsers,
    int durationSeconds,
    int rampUpSeconds,
    int totalRequests,
    int thinkTimeMs,
    String reportDir,
    String reportName,
    boolean openReport
) {

    public TestRequest {
        testType = Optional.ofNullable(testType).orElse(TestType.BENCHMARK);
        authConfig = Optional.ofNullable(authConfig).orElse(AuthConfig.none());
        endpoints = endpoints != null ? Collections.unmodifiableList(endpoints) : Collections.emptyList();
        virtualUsers = virtualUsers <= 0 ? 10 : virtualUsers;
        durationSeconds = durationSeconds <= 0 ? 60 : durationSeconds;
        rampUpSeconds = rampUpSeconds < 0 ? 10 : rampUpSeconds;
        totalRequests = totalRequests <= 0 ? 100 : totalRequests;
        thinkTimeMs = Math.max(thinkTimeMs, 0);
        reportDir = Optional.ofNullable(reportDir).orElse("./spirock-reports");
        reportName = Optional.ofNullable(reportName).orElse("spirock-report");
    }

    public boolean hasEndpoints() {
        return !endpoints.isEmpty();
    }
}

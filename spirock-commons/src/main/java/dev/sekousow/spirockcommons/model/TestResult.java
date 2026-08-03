package dev.sekousow.spirockcommons.model;

import dev.sekousow.spirockcommons.enums.TestType;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public record TestResult(
    String testId,
    TestType testType,
    String baseUrl,
    Instant startTime,
    Instant endTime,
    List<MetricsSummary> endpointMetrics,
    MetricsSummary globalMetrics,
    TestRequest testRequest,
    String status
) {

    public Duration duration() {
        return Duration.between(startTime, endTime);
    }

    public long durationSeconds() {
        return duration().getSeconds();
    }

    public boolean isSuccess() {
        return "SUCCESS".equals(status);
    }

    public boolean hasMultipleEndpoints() {
        return endpointMetrics != null && endpointMetrics.size() > 1;
    }

    public String formattedDuration() {
        long secs = durationSeconds();
        return "%dm %02ds".formatted(secs / 60, secs % 60);
    }
}

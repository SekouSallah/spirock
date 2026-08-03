package dev.sekousow.spirockcommons.model;

import java.util.List;
import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public record MetricsSummary(
    String endpointName,
    long totalRequests,
    long successRequests,
    long failedRequests,
    double errorRate,
    double avgResponseTimeMs,
    double minResponseTimeMs,
    double maxResponseTimeMs,
    double p50ResponseTimeMs,
    double p95ResponseTimeMs,
    double p99ResponseTimeMs,
    double throughputRps,
    long totalBytesReceived,
    long totalBytesSent,
    Map<Integer, Long> statusCodeDistribution,
    List<Double> responseTimeSeries,
    List<Double> throughputSeries
) {

    public String errorRateFormatted() {
        return "%.2f%%".formatted(errorRate * 100);
    }

    public String avgResponseTimeFormatted() {
        return "%.2f ms".formatted(avgResponseTimeMs);
    }

    public String throughputFormatted() {
        return "%.2f req/s".formatted(throughputRps);
    }

    public boolean hasCriticalErrors() {
        return errorRate > 0.05; // > 5%
    }

    public String healthStatus() {
        if (errorRate > 0.1) return "CRITICAL";
        if (errorRate > 0.05) return "WARNING";
        if (p95ResponseTimeMs > 2000) return "SLOW";
        return "HEALTHY";
    }
}

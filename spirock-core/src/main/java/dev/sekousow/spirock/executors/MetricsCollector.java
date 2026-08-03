package dev.sekousow.spirock.executors;

import dev.sekousow.spirockcommons.model.MetricsSummary;
import dev.sekousow.spirockcommons.model.RequestResult;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Collects and aggregates performance metrics from test execution results.
 * Thread-safe for concurrent access during parallel test execution.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class MetricsCollector {

    /**
     * Aggregates a list of request results into a comprehensive {@link MetricsSummary}.
     *
     * @param endpointName the name of the endpoint being measured
     * @param results      all request results collected during the test
     * @param durationSecs actual test duration in seconds
     * @return computed metrics summary
     */
    public MetricsSummary aggregate(String endpointName, List<RequestResult> results, double durationSecs) {
        if (results.isEmpty()) {
            return emptyMetrics(endpointName);
        }

        long total = results.size();
        long success = results.stream().filter(RequestResult::success).count();
        long failed = total - success;
        double errorRate = (double) failed / total;

        var responseTimes = results.stream()
                .filter(r -> r.responseTimeMs() >= 0)
                .mapToLong(RequestResult::responseTimeMs)
                .sorted()
                .boxed()
                .toList();

        double avg = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        double min = responseTimes.isEmpty() ? 0 : responseTimes.getFirst();
        double max = responseTimes.isEmpty() ? 0 : responseTimes.getLast();
        double p50 = percentile(responseTimes, 50);
        double p95 = percentile(responseTimes, 95);
        double p99 = percentile(responseTimes, 99);

        double throughput = durationSecs > 0 ? (double) total / durationSecs : 0;

        long totalBytesReceived = results.stream().mapToLong(RequestResult::responseBodyBytes).sum();
        long totalBytesSent = results.stream().mapToLong(RequestResult::requestBodyBytes).sum();

        var statusCodes = results.stream()
                .collect(Collectors.groupingBy(
                        r -> r.statusCode(),
                        Collectors.counting()
                ));

        // Build time series (group by batches of max 100 data points)
        var responseTimeSeries = buildTimeSeries(results, 100);
        var throughputSeries = buildThroughputSeries(results, 100, durationSecs);

        return new MetricsSummary(
                endpointName, total, success, failed, errorRate,
                avg, min, max, p50, p95, p99,
                throughput,
                totalBytesReceived, totalBytesSent,
                statusCodes,
                responseTimeSeries,
                throughputSeries
        );
    }

    /**
     * Computes the Nth percentile using linear interpolation.
     */
    public double percentile(List<Long> sorted, int percentile) {
        if (sorted.isEmpty()) return 0;
        if (sorted.size() == 1) return sorted.getFirst();

        double index = (percentile / 100.0) * (sorted.size() - 1);
        int lower = (int) Math.floor(index);
        int upper = (int) Math.ceil(index);

        if (lower == upper) return sorted.get(lower);

        double fraction = index - lower;
        return sorted.get(lower) * (1 - fraction) + sorted.get(upper) * fraction;
    }

    private List<Double> buildTimeSeries(List<RequestResult> results, int maxPoints) {
        if (results.size() <= maxPoints) {
            return results.stream()
                    .filter(r -> r.responseTimeMs() >= 0)
                    .map(r -> (double) r.responseTimeMs())
                    .toList();
        }

        // Sample evenly
        int step = results.size() / maxPoints;
        var series = new ArrayList<Double>();
        for (int i = 0; i < results.size(); i += step) {
            var r = results.get(i);
            if (r.responseTimeMs() >= 0) series.add((double) r.responseTimeMs());
        }
        return Collections.unmodifiableList(series);
    }

    private List<Double> buildThroughputSeries(List<RequestResult> results, int maxPoints, double totalSecs) {
        if (results.isEmpty() || totalSecs <= 0) return List.of();

        int buckets = Math.min(maxPoints, (int) totalSecs);
        double bucketSize = totalSecs / buckets;
        var counts = new int[buckets];

        var startTime = results.getFirst().timestamp();
        for (var result : results) {
            double elapsed = result.timestamp().toEpochMilli() / 1000.0
                    - startTime.toEpochMilli() / 1000.0;
            int bucket = Math.min((int) (elapsed / bucketSize), buckets - 1);
            if (bucket >= 0) counts[bucket]++;
        }

        var series = new ArrayList<Double>();
        for (int count : counts) {
            series.add((double) count / bucketSize);
        }
        return Collections.unmodifiableList(series);
    }

    private MetricsSummary emptyMetrics(String endpointName) {
        return new MetricsSummary(
                endpointName, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0,
                0, 0, 0,
                Map.of(), List.of(), List.of()
        );
    }
}

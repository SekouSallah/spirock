package dev.sekousow.spirock.executors;

import dev.sekousow.spirockcommons.model.RequestResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class MetricsCollectorTest {

    private final MetricsCollector collector = new MetricsCollector();

    @Test
    void shouldCalculateMetricsCorrectly() {
        var results = List.of(
                RequestResult.success("test", "http://test", "GET", 200, 100, 10, 0),
                RequestResult.success("test", "http://test", "GET", 200, 200, 10, 0),
                RequestResult.failure("test", "http://test", "GET", 300, "Error")
        );

        var summary = collector.aggregate("test", results, 1.0);

        assertThat(summary.totalRequests()).isEqualTo(3);
        assertThat(summary.successRequests()).isEqualTo(2);
        assertThat(summary.failedRequests()).isEqualTo(1);
        assertThat(summary.errorRate()).isCloseTo(0.333, within(0.01));
        
        assertThat(summary.minResponseTimeMs()).isEqualTo(100.0);
        assertThat(summary.maxResponseTimeMs()).isEqualTo(300.0);
        assertThat(summary.avgResponseTimeMs()).isEqualTo(200.0);
        
        assertThat(summary.throughputRps()).isEqualTo(3.0);
    }

    @Test
    void shouldCalculatePercentilesCorrectly() {
        var results = List.of(
                RequestResult.success("test", "http://test", "GET", 200, 10, 0, 0),
                RequestResult.success("test", "http://test", "GET", 200, 20, 0, 0),
                RequestResult.success("test", "http://test", "GET", 200, 30, 0, 0),
                RequestResult.success("test", "http://test", "GET", 200, 40, 0, 0),
                RequestResult.success("test", "http://test", "GET", 200, 50, 0, 0)
        );

        var summary = collector.aggregate("test", results, 1.0);

        assertThat(summary.p50ResponseTimeMs()).isEqualTo(30.0);
        assertThat(summary.p95ResponseTimeMs()).isCloseTo(48.0, within(0.5));
    }
}

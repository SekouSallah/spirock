package dev.sekousow.spirock.engine.impl;

import dev.sekousow.spirock.auth.AuthStrategyFactory;
import dev.sekousow.spirockcommons.model.TestRequest;
import dev.sekousow.spirockcommons.model.TestResult;
import dev.sekousow.spirockcommons.util.BannerPrinter;
import dev.sekousow.spirock.engine.AbstractTestEngine;
import dev.sekousow.spirock.executors.HttpRequestExecutor;
import dev.sekousow.spirock.executors.MetricsCollector;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Performance Testing Engine — measures response times and throughput
 * under a steady, moderate load to establish baseline performance metrics.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class PerformanceTestEngine extends AbstractTestEngine {

    public PerformanceTestEngine(
            HttpRequestExecutor executor,
            MetricsCollector metricsCollector,
            AuthStrategyFactory authStrategyFactory
    ) {
        super(executor, metricsCollector, authStrategyFactory);
    }

    @Override
    public TestResult execute(TestRequest request) {
        BannerPrinter.printInfo("Performance Test: measuring baseline metrics with %d users for %ds".formatted(
                request.virtualUsers(), request.durationSeconds()
        ));
        return runWithVirtualUsers(
                request,
                request.virtualUsers(),
                request.durationSeconds(),
                request.rampUpSeconds()
        );
    }

    @Override
    public String name() {
        return "Performance Testing";
    }
}

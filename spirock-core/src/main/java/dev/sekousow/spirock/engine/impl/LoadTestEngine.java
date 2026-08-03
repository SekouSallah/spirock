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
 * Load Testing Engine — simulates expected concurrent users over a sustained period.
 * Measures system behavior under normal-to-expected load conditions.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class LoadTestEngine extends AbstractTestEngine {

    public LoadTestEngine(
        HttpRequestExecutor executor,
        MetricsCollector metricsCollector,
        AuthStrategyFactory authStrategyFactory
    ) {
        super(executor, metricsCollector, authStrategyFactory);
    }

    @Override
    public TestResult execute(TestRequest request) {
        BannerPrinter.printInfo("Load Test: %d virtual users for %ds (ramp-up: %ds)".formatted(
            request.virtualUsers(), request.durationSeconds(), request.rampUpSeconds()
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
        return "Load Testing";
    }
}

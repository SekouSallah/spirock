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
 * Stress Testing Engine — gradually increases load beyond normal capacity
 * to find the breaking point of the system.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class StressTestEngine extends AbstractTestEngine {

    public StressTestEngine(
            HttpRequestExecutor executor,
            MetricsCollector metricsCollector,
            AuthStrategyFactory authStrategyFactory
    ) {
        super(executor, metricsCollector, authStrategyFactory);
    }

    @Override
    public TestResult execute(TestRequest request) {
        // Stress: use 3x the configured virtual users with aggressive ramp-up
        int stressUsers = request.virtualUsers() * 3;
        int rampUp = Math.min(request.rampUpSeconds(), 5);

        BannerPrinter.printWarning("Stress Test: pushing to %d virtual users (3x configured load)".formatted(stressUsers));
        BannerPrinter.printInfo("Duration: %ds | Ramp-up: %ds".formatted(request.durationSeconds(), rampUp));

        return runWithVirtualUsers(request, stressUsers, request.durationSeconds(), rampUp);
    }

    @Override
    public String name() {
        return "Stress Testing";
    }
}

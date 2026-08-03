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
 * Soak Testing Engine — runs extended tests to detect memory leaks,
 * resource exhaustion, and performance degradation over time.
 * Minimum recommended duration: 30 minutes. Warning issued for < 5 minutes.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class SoakTestEngine extends AbstractTestEngine {

    private static final int MIN_RECOMMENDED_DURATION_SECS = 300; // 5 minutes

    public SoakTestEngine(
            HttpRequestExecutor executor,
            MetricsCollector metricsCollector,
            AuthStrategyFactory authStrategyFactory
    ) {
        super(executor, metricsCollector, authStrategyFactory);
    }

    @Override
    public TestResult execute(TestRequest request) {
        if (request.durationSeconds() < MIN_RECOMMENDED_DURATION_SECS) {
            BannerPrinter.printWarning(
                    "Soak test duration is %ds (recommended minimum: 300s / 5 minutes). "
                            + "Short soak tests may not detect memory leaks.".formatted(request.durationSeconds())
            );
        }

        BannerPrinter.printInfo("Soak Test: %d users over %ds (%dm) — monitoring for degradation".formatted(
                request.virtualUsers(),
                request.durationSeconds(),
                request.durationSeconds() / 60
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
        return "Soak Testing";
    }
}

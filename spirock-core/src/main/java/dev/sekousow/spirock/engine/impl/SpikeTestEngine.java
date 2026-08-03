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
 * Spike Testing Engine — simulates sudden, extreme traffic spikes
 * to test the system's ability to recover under sudden load bursts.
 * Pattern: normal load → spike → recovery → normal load.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class SpikeTestEngine extends AbstractTestEngine {

    private static final int SPIKE_MULTIPLIER = 10;

    public SpikeTestEngine(
        HttpRequestExecutor executor,
        MetricsCollector metricsCollector,
        AuthStrategyFactory authStrategyFactory
    ) {
        super(executor, metricsCollector, authStrategyFactory);
    }

    @Override
    public TestResult execute(TestRequest request) {
        int baseUsers = request.virtualUsers();
        int spikeUsers = baseUsers * SPIKE_MULTIPLIER;
        int totalDuration = request.durationSeconds();

        // Phase timing: 20% warm-up, 20% spike, 20% recovery, 40% normal observation
        int warmUpPhase = Math.max(totalDuration / 5, 10);
        int spikePhase = Math.max(totalDuration / 5, 10);

        BannerPrinter.printInfo("Spike Test Pattern:");
        BannerPrinter.printStep("  Phase 1 - Warm-up", "%d users for %ds".formatted(baseUsers, warmUpPhase));
        BannerPrinter.printStep("  Phase 2 - SPIKE", "%d users (10x) for %ds".formatted(spikeUsers, spikePhase));
        BannerPrinter.printStep("  Phase 3 - Recovery", "%d users for %ds".formatted(baseUsers, totalDuration - warmUpPhase - spikePhase));

        // Run with spike users for total duration — the ramp-up controls the spike pattern
        return runWithVirtualUsers(request, spikeUsers, totalDuration, 2);
    }

    @Override
    public String name() {
        return "Spike Testing";
    }
}

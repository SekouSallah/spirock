package dev.sekousow.spirock.engine;

import dev.sekousow.spirockcommons.enums.TestType;
import dev.sekousow.spirockcommons.exception.SpiRockException;
import dev.sekousow.spirock.engine.impl.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Factory for creating {@link TestEngine} instances based on {@link TestType}.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class TestEngineFactory {

    @Inject LoadTestEngine loadTestEngine;
    @Inject StressTestEngine stressTestEngine;
    @Inject PerformanceTestEngine performanceTestEngine;
    @Inject SoakTestEngine soakTestEngine;
    @Inject SpikeTestEngine spikeTestEngine;
    @Inject BenchmarkEngine benchmarkEngine;

    public TestEngine create(TestType type) {
        return switch (type) {
            case LOAD        -> loadTestEngine;
            case STRESS      -> stressTestEngine;
            case PERFORMANCE -> performanceTestEngine;
            case SOAK        -> soakTestEngine;
            case SPIKE       -> spikeTestEngine;
            case BENCHMARK   -> benchmarkEngine;
        };
    }
}

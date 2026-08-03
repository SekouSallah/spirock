package dev.sekousow.spirock.engine;

import dev.sekousow.spirockcommons.model.TestRequest;
import dev.sekousow.spirockcommons.model.TestResult;

/**
 * Command interface for test execution engines.
 * Each implementation handles a specific test type strategy.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public interface TestEngine {

    /**
     * Executes the test according to the provided request configuration.
     *
     * @param request the complete test configuration
     * @return the aggregated test result with all metrics
     */
    TestResult execute(TestRequest request);

    /**
     * Returns a human-readable name for this test engine.
     */
    String name();
}

package dev.sekousow.spirock.report;

import dev.sekousow.spirockcommons.model.TestResult;

import java.nio.file.Path;

/**
 * Interface for generating test execution reports.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public interface ReportGenerator {

    /**
     * Generates a report from the given test result and saves it to a file.
     *
     * @param result the test execution result containing all metrics
     * @return the path to the generated report file
     */
    Path generate(TestResult result);
}

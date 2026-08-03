package dev.sekousow.spirock.cli.mixin;

import picocli.CommandLine.Option;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class TestMixin {

    @Option(
            names = {"--virtual-users", "-u"},
            description = "Number of concurrent virtual users (default: 10)",
            defaultValue = "10",
            paramLabel = "<n>"
    )
    private int virtualUsers;

    @Option(
            names = {"--duration", "-d"},
            description = "Test duration in seconds (default: 60)",
            defaultValue = "60",
            paramLabel = "<seconds>"
    )
    private int durationSeconds;

    @Option(
            names = {"--ramp-up"},
            description = "Ramp-up period in seconds (default: 10)",
            defaultValue = "10",
            paramLabel = "<seconds>"
    )
    private int rampUpSeconds;

    @Option(
            names = {"--requests", "-n"},
            description = "Total number of requests for benchmark mode (default: 100)",
            defaultValue = "100",
            paramLabel = "<n>"
    )
    private int totalRequests;

    @Option(
            names = {"--think-time"},
            description = "Think time between requests in milliseconds (default: 0)",
            defaultValue = "0",
            paramLabel = "<ms>"
    )
    private int thinkTimeMs;

    @Option(
            names = {"--report-dir"},
            description = "Output directory for the HTML report (default: ./spirock-reports)",
            defaultValue = "./spirock-reports",
            paramLabel = "<dir>"
    )
    private String reportDir;

    @Option(
            names = {"--report-name"},
            description = "Report file name without extension (default: spirock-report)",
            defaultValue = "spirock-report",
            paramLabel = "<name>"
    )
    private String reportName;

    @Option(
            names = {"--open-report"},
            description = "Open the HTML report in the default browser after generation"
    )
    private boolean openReport;

    public int getVirtualUsers() {
        return virtualUsers;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getRampUpSeconds() {
        return rampUpSeconds;
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public int getThinkTimeMs() {
        return thinkTimeMs;
    }

    public String getReportDir() {
        return reportDir;
    }

    public String getReportName() {
        return reportName;
    }

    public boolean isOpenReport() {
        return openReport;
    }
}

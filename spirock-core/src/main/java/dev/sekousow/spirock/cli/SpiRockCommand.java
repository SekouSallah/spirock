package dev.sekousow.spirock.cli;

import dev.sekousow.spirock.cli.mixin.AuthMixin;
import dev.sekousow.spirock.cli.mixin.EndpointMixin;
import dev.sekousow.spirock.cli.mixin.TestMixin;
import dev.sekousow.spirock.engine.TestEngineFactory;
import dev.sekousow.spirock.report.ReportGenerator;
import dev.sekousow.spirockcommons.enums.TestType;
import dev.sekousow.spirockcommons.exception.SpiRockException;
import dev.sekousow.spirockcommons.model.TestRequest;
import dev.sekousow.spirockcommons.util.BannerPrinter;
import dev.sekousow.spirockcommons.util.ConfigFileLoader;
import jakarta.inject.Inject;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Option;

import java.awt.*;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@Command(
        name = "spirock",
        mixinStandardHelpOptions = true,
        versionProvider = SpiRockVersionProvider.class,
        description = {
                "%n  ⚡ Spirock — Professional API Performance Testing Tool%n",
                "  Execute load, stress, performance, soak, spike and benchmark tests",
                "  against any HTTP/HTTPS API with comprehensive HTML reporting.%n"
        },
        footer = {
                "%n  Examples:%n",
                "  # Basic load test",
                "  spirock --url=https://api.example.com --type=load --virtual-users=50 --duration=60%n",
                "  # Benchmark with Basic Auth",
                "  spirock --url=https://api.example.com --type=benchmark --auth-type=basic \\",
                "          --username=admin --password=secret --endpoint=/api/users%n",
                "  # Keycloak OIDC test",
                "  spirock --url=https://api.example.com --type=performance \\",
                "          --auth-type=oidc --keycloak-url=https://auth.example.com \\",
                "          --keycloak-client-id=spirock --keycloak-client-secret=secret%n",
                "  # From config file",
                "  spirock --config=./spirock-config.yaml%n"
        },
        headerHeading = "%n",
        synopsisHeading = "  Usage:%n    ",
        descriptionHeading = "%n  Description:%n",
        parameterListHeading = "%n  Parameters:%n",
        optionListHeading = "%n  Options:%n",
        footerHeading = "%n"
)
public class SpiRockCommand implements Runnable {

    private static final String VERSION = "1.0.0";

    @Mixin
    private AuthMixin authMixin;

    @Mixin
    private EndpointMixin endpointMixin;

    @Mixin
    private TestMixin testMixin;

    @Option(
            names = {"--url"},
            description = "Base URL of the API to test (e.g. https://api.example.com)",
            paramLabel = "<url>"
    )
    private String baseUrl;

    @Option(
            names = {"--type"},
            description = "Test type: load, stress, performance, soak, spike, benchmark (default: benchmark)",
            defaultValue = "benchmark",
            paramLabel = "<type>"
    )
    private String testType;

    @Option(
            names = {"--config"},
            description = "Path to YAML or JSON configuration file",
            paramLabel = "<file>"
    )
    private Path configFile;

    @Inject
    TestEngineFactory testEngineFactory;

    @Inject
    ReportGenerator reportGenerator;

    @Override
    public void run() {
        BannerPrinter.printBanner(VERSION);

        try {
            var request = buildTestRequest();
            validateRequest(request);

            BannerPrinter.printStep("Target URL", request.baseUrl());
            BannerPrinter.printStep("Test Type", request.testType().getDescription());
            BannerPrinter.printStep("Auth Type", request.authConfig().type().getDescription());
            BannerPrinter.printStep("Virtual Users", String.valueOf(request.virtualUsers()));
            BannerPrinter.printStep("Duration", request.durationSeconds() + "s");
            BannerPrinter.printStep("Endpoints", request.endpoints().size() + " configured");
            BannerPrinter.printSeparator();

            BannerPrinter.printInfo("Starting test execution...");
            System.out.println();

            var engine = testEngineFactory.create(request.testType());
            var startTime = Instant.now();
            var result = engine.execute(request);

            BannerPrinter.printSeparator();
            BannerPrinter.printInfo("Generating HTML report...");

            var reportPath = reportGenerator.generate(result);

            BannerPrinter.printSuccess("Test completed in " + result.formattedDuration());
            BannerPrinter.printSuccess("Report generated: " + reportPath.toAbsolutePath());

            var global = result.globalMetrics();
            System.out.println();
            BannerPrinter.printInfo("Quick Summary:");
            BannerPrinter.printStep("  Total Requests", String.valueOf(global.totalRequests()));
            BannerPrinter.printStep("  Success Rate", "%.1f%%".formatted((1 - global.errorRate()) * 100));
            BannerPrinter.printStep("  Avg Response Time", global.avgResponseTimeFormatted());
            BannerPrinter.printStep("  P95 Response Time", "%.2f ms".formatted(global.p95ResponseTimeMs()));
            BannerPrinter.printStep("  Throughput", global.throughputFormatted());
            BannerPrinter.printStep("  Status", global.healthStatus());
            System.out.println();

            if (testMixin.isOpenReport()) {
                openInBrowser(reportPath);
            }

        } catch (SpiRockException e) {
            BannerPrinter.printError(e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            BannerPrinter.printError("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            System.exit(2);
        }
    }

    private TestRequest buildTestRequest() {
        if (configFile != null) {
            BannerPrinter.printInfo("Loading configuration from: " + configFile);
            var config = ConfigFileLoader.load(configFile);
            var spirock = config.spirock();

            var loadCfg = Optional.ofNullable(spirock.load());
            return new TestRequest(
                    spirock.url(),
                    spirock.type() != null ? TestType.fromCli(spirock.type()) : TestType.BENCHMARK,
                    spirock.auth() != null ? spirock.auth() : authMixin.toAuthConfig(),
                    spirock.endpoints() != null ? spirock.endpoints() : endpointMixin.toEndpointConfigs(),
                    loadCfg.map(l -> l.virtualUsers() != null ? l.virtualUsers() : testMixin.getVirtualUsers()).orElse(testMixin.getVirtualUsers()),
                    loadCfg.map(l -> parseDurationToSeconds(l.duration(), testMixin.getDurationSeconds())).orElse(testMixin.getDurationSeconds()),
                    loadCfg.map(l -> parseDurationToSeconds(l.rampUp(), testMixin.getRampUpSeconds())).orElse(testMixin.getRampUpSeconds()),
                    loadCfg.map(l -> l.requests() != null ? l.requests() : testMixin.getTotalRequests()).orElse(testMixin.getTotalRequests()),
                    loadCfg.map(l -> l.thinkTime() != null ? l.thinkTime() : testMixin.getThinkTimeMs()).orElse(testMixin.getThinkTimeMs()),
                    testMixin.getReportDir(),
                    testMixin.getReportName(),
                    testMixin.isOpenReport()
            );
        }

        return new TestRequest(
                baseUrl,
                TestType.fromCli(testType),
                authMixin.toAuthConfig(),
                endpointMixin.toEndpointConfigs(),
                testMixin.getVirtualUsers(),
                testMixin.getDurationSeconds(),
                testMixin.getRampUpSeconds(),
                testMixin.getTotalRequests(),
                testMixin.getThinkTimeMs(),
                testMixin.getReportDir(),
                testMixin.getReportName(),
                testMixin.isOpenReport()
        );
    }

    private void validateRequest(TestRequest request) {
        if (request.baseUrl() == null || request.baseUrl().isBlank()) {
            throw new SpiRockException(
                    "Missing required option: --url. Please provide the base URL of the API to test."
            );
        }
        if (!request.baseUrl().startsWith("http://") && !request.baseUrl().startsWith("https://")) {
            throw new SpiRockException(
                    "Invalid URL format: '%s'. URL must start with http:// or https://", request.baseUrl()
            );
        }
    }

    private int parseDurationToSeconds(String duration, int defaultValue) {
        if (duration == null) return defaultValue;
        try {
            if (duration.endsWith("s")) return Integer.parseInt(duration.replace("s", "").trim());
            if (duration.endsWith("m")) return Integer.parseInt(duration.replace("m", "").trim()) * 60;
            return Integer.parseInt(duration);
        } catch (NumberFormatException e) {
            BannerPrinter.printWarning("Cannot parse duration '%s', using default: %d".formatted(duration, defaultValue));
            return defaultValue;
        }
    }

    private void openInBrowser(Path reportPath) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(reportPath.toUri());
            } else {
                BannerPrinter.printWarning("Cannot open browser automatically. Open manually: " + reportPath.toAbsolutePath());
            }
        } catch (Exception e) {
            BannerPrinter.printWarning("Could not open report in browser: " + e.getMessage());
        }
    }
}

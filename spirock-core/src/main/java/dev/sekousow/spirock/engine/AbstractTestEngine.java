package dev.sekousow.spirock.engine;

import dev.sekousow.spirock.auth.AuthStrategyFactory;
import dev.sekousow.spirock.executors.HttpRequestExecutor;
import dev.sekousow.spirock.executors.MetricsCollector;
import dev.sekousow.spirockcommons.model.RequestResult;
import dev.sekousow.spirockcommons.model.TestRequest;
import dev.sekousow.spirockcommons.model.TestResult;
import dev.sekousow.spirockcommons.util.BannerPrinter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Base class providing common test execution logic shared by all engine implementations.
 * Uses Java 21 Virtual Threads via {@link Executors#newVirtualThreadPerTaskExecutor()}.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public abstract class AbstractTestEngine implements TestEngine {

    protected final HttpRequestExecutor executor;
    protected final MetricsCollector metricsCollector;
    protected final AuthStrategyFactory authStrategyFactory;

    protected AbstractTestEngine() {
        this.executor = null;
        this.metricsCollector = null;
        this.authStrategyFactory = null;
    }

    protected AbstractTestEngine(
            HttpRequestExecutor executor,
            MetricsCollector metricsCollector,
            AuthStrategyFactory authStrategyFactory
    ) {
        this.executor = executor;
        this.metricsCollector = metricsCollector;
        this.authStrategyFactory = authStrategyFactory;
    }

    /**
     * Runs a fixed number of virtual users in parallel, cycling through endpoints.
     * Ramps up users gradually during the ramp-up period.
     */
    protected TestResult runWithVirtualUsers(
            TestRequest request,
            int virtualUsers,
            int durationSecs,
            int rampUpSecs
    ) {
        var auth = authStrategyFactory.create(request.authConfig());
        var startTime = Instant.now();
        var endTime = startTime.plusSeconds(durationSecs);

        // All results, thread-safe
        var allResults = new CopyOnWriteArrayList<RequestResult>();
        var requestCounter = new AtomicInteger(0);
        var totalEstimated = virtualUsers * durationSecs;

        try (var threadPool = Executors.newVirtualThreadPerTaskExecutor()) {

            // Ramp-up: launch users progressively
            long rampDelay = rampUpSecs > 0 ? (rampUpSecs * 1000L) / virtualUsers : 0;

            for (int user = 0; user < virtualUsers; user++) {
                if (rampDelay > 0 && user > 0) {
                    try {
                        Thread.sleep(rampDelay);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }

                threadPool.submit(() -> {
                    while (Instant.now().isBefore(endTime)) {
                        for (var endpoint : request.endpoints()) {
                            if (Instant.now().isAfter(endTime)) break;

                            var result = executor.execute(
                                    request.baseUrl(), endpoint, auth, request.thinkTimeMs()
                            );
                            allResults.add(result);

                            int done = requestCounter.incrementAndGet();
                            BannerPrinter.printProgressBar(
                                    Math.min(done, totalEstimated), totalEstimated,
                                    "%d req | last: %dms | errors: %d".formatted(
                                            done, result.responseTimeMs(),
                                            (long) allResults.stream().filter(r -> !r.success()).count()
                                    )
                            );
                        }
                    }
                });
            }

            threadPool.shutdown();
            threadPool.awaitTermination(durationSecs + 60L, TimeUnit.SECONDS);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println(); // end progress bar line

        return buildTestResult(request, allResults, startTime, durationSecs);
    }

    /**
     * Runs exactly N requests in total, spread across all virtual users.
     */
    protected TestResult runFixedRequests(TestRequest request, int totalRequests, int virtualUsers) {
        var auth = authStrategyFactory.create(request.authConfig());
        var startTime = Instant.now();
        var allResults = new CopyOnWriteArrayList<RequestResult>();
        var counter = new AtomicInteger(0);

        try (var threadPool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < totalRequests; i++) {
                final int requestIndex = i;
                final var endpoint = request.endpoints().get(requestIndex % request.endpoints().size());
                threadPool.submit(() -> {
                    var result = executor.execute(request.baseUrl(), endpoint, auth, request.thinkTimeMs());
                    allResults.add(result);
                    int done = counter.incrementAndGet();
                    BannerPrinter.printProgressBar(done, totalRequests,
                            "%d/%d | last: %dms".formatted(done, totalRequests, result.responseTimeMs()));
                });
            }
            threadPool.shutdown();
            threadPool.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println();
        var endTime = Instant.now();
        double actualDuration = (endTime.toEpochMilli() - startTime.toEpochMilli()) / 1000.0;

        return buildTestResult(request, allResults, startTime, (int) actualDuration);
    }

    private TestResult buildTestResult(
            TestRequest request,
            List<RequestResult> results,
            Instant startTime,
            int durationSecs
    ) {
        var endTime = Instant.now();

        // Group results by endpoint name
        var byEndpoint = results.stream()
                .collect(Collectors.groupingBy(RequestResult::endpointName));

        var endpointMetrics = byEndpoint.entrySet().stream()
                .map(e -> metricsCollector.aggregate(e.getKey(), e.getValue(), durationSecs))
                .toList();

        // Global metrics across all endpoints
        var globalMetrics = metricsCollector.aggregate("Global", results, durationSecs);

        return new TestResult(
                UUID.randomUUID().toString(),
                request.testType(),
                request.baseUrl(),
                startTime,
                endTime,
                endpointMetrics,
                globalMetrics,
                request,
                "SUCCESS"
        );
    }
}

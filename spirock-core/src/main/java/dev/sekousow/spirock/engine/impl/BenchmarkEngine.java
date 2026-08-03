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
 * API Benchmarking Engine — executes a fixed number of requests to measure
 * raw API throughput and latency. Uses maximum concurrency for accurate benchmarking.
 *
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
@ApplicationScoped
public class BenchmarkEngine extends AbstractTestEngine {

    public BenchmarkEngine(
            HttpRequestExecutor executor,
            MetricsCollector metricsCollector,
            AuthStrategyFactory authStrategyFactory
    ) {
        super(executor, metricsCollector, authStrategyFactory);
    }

    @Override
    public TestResult execute(TestRequest request) {
        BannerPrinter.printInfo("API Benchmark: %d total requests with %d concurrent workers".formatted(
                request.totalRequests(), request.virtualUsers()
        ));
        return runFixedRequests(request, request.totalRequests(), request.virtualUsers());
    }

    @Override
    public String name() {
        return "API Benchmarking";
    }
}

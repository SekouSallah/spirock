package dev.sekousow.spirockcommons.enums;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public enum TestType {

    LOAD("load", "Load Testing — Simulates expected concurrent users"),
    STRESS("stress", "Stress Testing — Pushes system beyond normal capacity"),
    PERFORMANCE("performance", "Performance Testing — Measures response under normal load"),
    SOAK("soak", "Soak Testing — Extended duration to detect memory leaks"),
    SPIKE("spike", "Spike Testing — Sudden traffic spikes"),
    BENCHMARK("benchmark", "API Benchmarking — Measures raw API throughput and latency");

    private final String cliValue;
    private final String description;

    TestType(String cliValue, String description) {
        this.cliValue = cliValue;
        this.description = description;
    }

    public String getCliValue() {
        return cliValue;
    }

    public String getDescription() {
        return description;
    }

    public static TestType fromCli(String value) {
        for (TestType type : values()) {
            if (type.cliValue.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException(
                "Unknown test type: '%s'. Valid values: load, stress, performance, soak, spike, benchmark".formatted(value)
        );
    }
}

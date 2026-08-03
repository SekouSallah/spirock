package dev.sekousow.spirockcommons.exception;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class TestExecutionException extends SpiRockException {

    public TestExecutionException(String message) {
        super(message);
    }

    public TestExecutionException(String message, Throwable cause) {
        super(message, cause);
    }

    public TestExecutionException(String format, Object... args) {
        super(format.formatted(args));
    }
}

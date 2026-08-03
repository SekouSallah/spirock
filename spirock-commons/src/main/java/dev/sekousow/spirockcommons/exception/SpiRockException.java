package dev.sekousow.spirockcommons.exception;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class SpiRockException extends RuntimeException {

    public SpiRockException(String message) {
        super(message);
    }

    public SpiRockException(String message, Throwable cause) {
        super(message, cause);
    }

    public SpiRockException(String format, Object... args) {
        super(format.formatted(args));
    }
}

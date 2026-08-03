package dev.sekousow.spirockcommons.exception;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class AuthenticationException extends SpiRockException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }

    public AuthenticationException(String format, Object... args) {
        super(format.formatted(args));
    }
}

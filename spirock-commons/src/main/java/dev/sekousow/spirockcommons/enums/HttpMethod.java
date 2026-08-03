package dev.sekousow.spirockcommons.enums;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public enum HttpMethod {
    GET, POST, PUT, DELETE, PATCH, HEAD, OPTIONS;

    public static HttpMethod fromString(String value) {
        return HttpMethod.valueOf(value.toUpperCase());
    }
}

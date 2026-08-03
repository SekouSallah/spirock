package dev.sekousow.spirock.auth.impl;

import dev.sekousow.spirock.auth.AuthenticationStrategy;

import java.util.Map;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public class NoAuthStrategy implements AuthenticationStrategy {

    public static final NoAuthStrategy INSTANCE = new NoAuthStrategy();

    private NoAuthStrategy() {
    }

    @Override
    public Map<String, String> resolveHeaders() {
        return Map.of();
    }

    @Override
    public String describe() {
        return "No Authentication";
    }
}

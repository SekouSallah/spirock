package dev.sekousow.spirockcommons.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dev.sekousow.spirockcommons.exception.SpiRockException;
import dev.sekousow.spirockcommons.model.AuthConfig;
import dev.sekousow.spirockcommons.model.EndpointConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * @author Sékou Sallah Sow <sowsekou@hotmail.com>
 */
public final class ConfigFileLoader {

    private static final ObjectMapper YAML_MAPPER = createYamlMapper();
    private static final ObjectMapper JSON_MAPPER = createJsonMapper();

    private ConfigFileLoader() {
    }

    private static ObjectMapper createYamlMapper() {
        var mapper = new ObjectMapper(new YAMLFactory());
        mapper.registerModule(new JavaTimeModule());
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        return mapper;
    }

    private static ObjectMapper createJsonMapper() {
        var mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        return mapper;
    }

    public static ConfigFile load(Path configPath) {
        if (!Files.exists(configPath)) {
            throw new SpiRockException("Configuration file not found: %s", configPath);
        }

        var filename = configPath.getFileName().toString().toLowerCase();
        try {
            var content = Files.readString(configPath);
            var mapper = filename.endsWith(".yaml") || filename.endsWith(".yml")
                    ? YAML_MAPPER
                    : JSON_MAPPER;
            return mapper.readValue(content, ConfigFile.class);
        } catch (IOException e) {
            throw new SpiRockException("Failed to parse configuration file '%s': %s", configPath, e.getMessage());
        }
    }

    /**
     * Inner class representing the structure of the config file.
     */
    public record ConfigFile(
            SpiRockConfig spirock
    ) {
        public record SpiRockConfig(
                String type,
                String url,
                AuthConfig auth,
                java.util.List<EndpointConfig> endpoints,
                LoadConfig load
        ) {
        }

        public record LoadConfig(
                Integer virtualUsers,
                String duration,
                String rampUp,
                Integer requests,
                Integer thinkTime
        ) {
        }
    }
}

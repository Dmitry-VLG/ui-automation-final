package ru.kobzev.qa.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

public final class TestConfig {
    private static final Properties DEFAULTS = loadDefaults();

    private TestConfig() {
    }

    public static String value(String key) {
        String value = System.getProperty(key, DEFAULTS.getProperty(key));
        if (value == null) {
            throw new IllegalArgumentException("Unknown configuration property: " + key);
        }
        return value.trim();
    }

    public static boolean flag(String key) {
        return switch (value(key)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(key + " must be true or false");
        };
    }

    public static Duration seconds(String key) {
        int seconds = Integer.parseInt(value(key));
        if (seconds <= 0) {
            throw new IllegalArgumentException(key + " must be a positive number of seconds");
        }
        return Duration.ofSeconds(seconds);
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream stream = TestConfig.class.getResourceAsStream("/config.properties")) {
            if (stream == null) {
                throw new IllegalStateException("config.properties is missing from the test classpath");
            }
            properties.load(stream);
            return properties;
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot read config.properties", error);
        }
    }
}

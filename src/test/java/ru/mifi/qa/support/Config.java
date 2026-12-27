package ru.mifi.qa.support;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = new Properties();

    static {
        try (InputStream input = Config.class.getResourceAsStream("/config.properties")) {
            DEFAULTS.load(Objects.requireNonNull(input, "config.properties not found"));
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Config() {}

    public static String get(String key) {
        String value = System.getProperty(key, DEFAULTS.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing setting: " + key);
        }
        return value.trim();
    }

    public static Duration timeout(String key) {
        return Duration.ofSeconds(Long.parseLong(get(key)));
    }
}

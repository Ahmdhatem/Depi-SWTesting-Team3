package com.graduation.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Central, read-only access to framework configuration.
 *
 * <p>Resolution order for every key: JVM system property ({@code -Dkey=value}), then environment
 * variable (upper-cased, dots replaced by underscores), then the selected profile file
 * ({@code config/<env>.properties}), then {@code config/default.properties}.
 */
public final class TestConfig {

    private static final String CONFIG_DIRECTORY = "config/";
    private static final String DEFAULT_PROFILE = "default";
    private static final String PROFILE_PROPERTY = "env";

    private static final String BASE_URL_KEY = "base.url";
    private static final String HEADLESS_KEY = "headless";
    private static final String EXPLICIT_TIMEOUT_SECONDS_KEY = "timeout.explicit.seconds";
    private static final String SLOW_MOTION_ENABLED_KEY = "slowmotion.enabled";
    private static final String SLOW_MOTION_DELAY_MILLIS_KEY = "slowmotion.delay.millis";
    private static final String REPORT_PATH_KEY = "report.path";
    private static final String REPORT_PROJECT_KEY = "report.project";
    private static final String REPORT_AUTHOR_KEY = "report.author";
    private static final String SCREENSHOT_DIRECTORY_KEY = "screenshot.directory";
    private static final String PASSWORD_KEY = "saucedemo.password";

    private static final Properties PROPERTIES = loadProperties();

    private TestConfig() {
    }

    public static String baseUrl() {
        return get(BASE_URL_KEY);
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get(HEADLESS_KEY));
    }

    public static Duration explicitWaitTimeout() {
        return Duration.ofSeconds(Long.parseLong(get(EXPLICIT_TIMEOUT_SECONDS_KEY)));
    }

    public static boolean isSlowMotionEnabled() {
        return Boolean.parseBoolean(get(SLOW_MOTION_ENABLED_KEY));
    }

    public static Duration slowMotionDelay() {
        return Duration.ofMillis(Long.parseLong(get(SLOW_MOTION_DELAY_MILLIS_KEY)));
    }

    public static Path reportPath() {
        return Path.of(get(REPORT_PATH_KEY));
    }

    public static String reportProject() {
        return get(REPORT_PROJECT_KEY);
    }

    public static String reportAuthor() {
        return get(REPORT_AUTHOR_KEY);
    }

    public static Path screenshotDirectory() {
        return Path.of(get(SCREENSHOT_DIRECTORY_KEY));
    }

    public static String password() {
        return get(PASSWORD_KEY);
    }

    private static String get(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(toEnvironmentVariableName(key));
        }
        if (value == null) {
            value = PROPERTIES.getProperty(key);
        }
        if (value == null) {
            throw new IllegalStateException("Missing configuration value for key: " + key);
        }
        return value.trim();
    }

    private static String toEnvironmentVariableName(String key) {
        return key.toUpperCase().replace('.', '_');
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        load(properties, DEFAULT_PROFILE);

        String profile = System.getProperty(PROFILE_PROPERTY, DEFAULT_PROFILE);
        if (!DEFAULT_PROFILE.equals(profile)) {
            load(properties, profile);
        }
        return properties;
    }

    private static void load(Properties target, String profile) {
        String resource = CONFIG_DIRECTORY + profile + ".properties";
        try (InputStream stream = TestConfig.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalArgumentException("Configuration profile not found on classpath: " + resource);
            }
            target.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read configuration profile: " + resource, e);
        }
    }
}

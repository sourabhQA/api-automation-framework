package com.sdet.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads config.properties, then config-<env>.properties on top if an env is set.
 * System properties win over environment variables, which win over the files.
 */
public final class ConfigManager {

    private static final Properties FILE_PROPS = loadFiles();

    private ConfigManager() {
    }

    public static String baseUrl()      { return require("base.url"); }
    public static String authPath()     { return require("auth.path"); }
    public static String clientId()     { return require("client.id"); }
    public static String clientSecret() { return require("client.secret"); }
    public static int authMaxRetries()  { return requireInt("auth.max.retries"); }
    public static int httpTimeoutMs()   { return requireInt("http.timeout.ms"); }
    public static boolean logAll()      { return Boolean.parseBoolean(get("log.all")); }

    /** Returns the value, or null if the key is not set anywhere. */
    public static String get(String key) {
        String fromSystem = System.getProperty(key);
        if (isSet(fromSystem)) return fromSystem.trim();

        String fromEnv = System.getenv(toEnvName(key));
        if (isSet(fromEnv)) return fromEnv.trim();

        String fromFile = FILE_PROPS.getProperty(key);
        return isSet(fromFile) ? fromFile.trim() : null;
    }

    /** Like get(), but throws if the key is missing. */
    public static String require(String key) {
        String value = get(key);
        if (value == null) {
            throw new IllegalStateException("Missing config '" + key + "'. Set it in config.properties, as -D"
                    + key + "=..., or as env var " + toEnvName(key));
        }
        return value;
    }

    public static int requireInt(String key) {
        String value = require(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Config '" + key + "' must be a whole number but was '" + value + "'", e);
        }
    }

    /** base.url -> BASE_URL, auth-path -> AUTH_PATH */
    static String toEnvName(String key) {
        return key.toUpperCase().replace('.', '_').replace('-', '_');
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }

    private static Properties loadFiles() {
        Properties props = new Properties();
        load(props, "config.properties");

        String env = System.getProperty("env", System.getenv("ENV"));
        if (isSet(env)) {
            load(props, "config-" + env.trim() + ".properties");
        }
        return props;
    }

    private static void load(Properties props, String fileName) {
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in == null) {
                throw new IllegalStateException("Config file '" + fileName + "' not found on the classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config file '" + fileName + "'", e);
        }
    }
}

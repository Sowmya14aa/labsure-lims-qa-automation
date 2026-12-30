package com.labsure.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Centralized configuration loader supporting:
 *   1. JVM system properties (-Dbase.url=...)
 *   2. Environment variables (QA_BASE_URL, QA_API_BASE_URL, etc.)
 *   3. config.properties defaults
 */
public final class ConfigManager {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                PROPS.load(is);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ConfigManager() {}

    public static String get(String key, String envVar, String fallback) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) return sys.trim();

        if (envVar != null) {
            String env = System.getenv(envVar);
            if (env != null && !env.isBlank()) return env.trim();
        }

        String prop = PROPS.getProperty(key);
        if (prop != null && !prop.isBlank()) return prop.trim();

        return fallback;
    }

    public static String baseUrl() {
        return get("base.url", "QA_BASE_URL", "http://localhost:5173");
    }

    public static String apiBaseUrl() {
        return get("api.base.url", "QA_API_BASE_URL", "http://localhost:8080/api");
    }

    public static String browser() {
        return get("browser", "QA_BROWSER", "chrome").toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "QA_HEADLESS", "true"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(get("timeout.seconds", "QA_TIMEOUT_SECONDS", "12"));
    }

    public static String dbUrl() {
        return get("db.url", "QA_DB_URL",
                "jdbc:mysql://localhost:3306/labsure_lims?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String dbUser() {
        return get("db.user", "QA_DB_USER", "labsure_user");
    }

    public static String dbPassword() {
        return get("db.password", "QA_DB_PASSWORD", "");
    }

    public static String adminUser() { return get("admin.username", "QA_ADMIN_USER", "admin"); }
    public static String adminPass() { return get("admin.password", "QA_ADMIN_PASS", "Admin@123"); }
    public static String techUser() { return get("tech.username", "QA_TECH_USER", "technician"); }
    public static String techPass() { return get("tech.password", "QA_TECH_PASS", "Tech@123"); }
    public static String reviewerUser() { return get("reviewer.username", "QA_REVIEWER_USER", "reviewer"); }
    public static String reviewerPass() { return get("reviewer.password", "QA_REVIEWER_PASS", "Review@123"); }
    public static String viewerUser() { return get("viewer.username", "QA_VIEWER_USER", "viewer"); }
    public static String viewerPass() { return get("viewer.password", "QA_VIEWER_PASS", "Viewer@123"); }
}

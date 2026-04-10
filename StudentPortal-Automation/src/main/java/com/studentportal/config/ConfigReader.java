package com.studentportal.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton config reader.
 * Priority (highest → lowest): JVM system property (-Dkey=value) › config.properties
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties props = new Properties();

    static {
        String file = "config.properties";
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream(file)) {
            if (is == null) throw new RuntimeException(file + " not found on classpath");
            props.load(is);
            log.info("Loaded {}", file);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + file, e);
        }
    }

    private ConfigReader() {}

    // ── Core getters ─────────────────────────────────────────────────────────

    public static String get(String key) {
        String v = System.getProperty(key, props.getProperty(key));
        if (v == null) throw new RuntimeException("Missing config key: " + key);
        return v.trim();
    }

    public static String get(String key, String defaultValue) {
        return System.getProperty(key, props.getProperty(key, defaultValue)).trim();
    }

    public static int getInt(String key)         { return Integer.parseInt(get(key)); }
    public static boolean getBoolean(String key) { return Boolean.parseBoolean(get(key)); }

    // ── Convenience accessors ─────────────────────────────────────────────────

    public static String  getBaseUrl()          { return get("base.url"); }
    public static String  getBrowser()          { return get("browser", "chrome"); }
    public static String  getUsername()         { return get("username"); }
    public static String  getPassword()         { return get("password"); }
    public static String  getUniversityName()    { return get("university.name"); }
    public static String  getExpectedRedirect() { return get("expected.redirect"); }
    public static boolean isHeadless()          { return getBoolean("headless"); }
    public static int     getExplicitWait()     { return getInt("explicit.wait"); }
    public static int     getPageLoadTimeout()  { return getInt("page.load.timeout"); }
    public static int     getRedirectWait()     { return getInt("redirect.wait"); }
    public static String  getReportsDir()       { return get("reports.dir", "test-output/extent-reports"); }
    public static String  getScreenshotsDir()   { return get("screenshots.dir", "test-output/screenshots"); }
    public static boolean isScreenshotOnFail()  { return getBoolean("screenshot.on.failure"); }
}

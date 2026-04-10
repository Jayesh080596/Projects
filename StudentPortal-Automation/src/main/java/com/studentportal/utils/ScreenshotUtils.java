package com.studentportal.utils;

import com.studentportal.config.ConfigReader;
import com.studentportal.driver.DriverFactory;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility for capturing and saving screenshots.
 */
public final class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);

    private ScreenshotUtils() {}

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Captures a screenshot and saves it to the configured screenshots directory.
     *
     * @param scenarioName Name of the current scenario (used in filename).
     * @return Absolute path of the saved file, or empty string on failure.
     */
    public static String capture(String scenarioName) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            log.warn("No driver available — screenshot skipped");
            return "";
        }
        return capture(driver, scenarioName);
    }

    public static String capture(WebDriver driver, String scenarioName) {
        try {
            File src  = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String safeName = scenarioName.replaceAll("[^a-zA-Z0-9_\\-]", "_");

            File destDir = new File(ConfigReader.getScreenshotsDir());
            if (!destDir.exists()) destDir.mkdirs();

            File dest = new File(destDir, safeName + "_" + ts + ".png");
            FileUtils.copyFile(src, dest);

            log.info("Screenshot saved: {}", dest.getAbsolutePath());
            return dest.getAbsolutePath();

        } catch (IOException e) {
            log.error("Failed to save screenshot: {}", e.getMessage());
            return "";
        }
    }

    /**
     * Returns the screenshot as a base64-encoded string (for embedding in HTML reports).
     */
    public static byte[] captureAsBytes() {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) return new byte[0];
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture screenshot bytes: {}", e.getMessage());
            return new byte[0];
        }
    }

    public static String captureAsBase64() {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) return "";
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture base64 screenshot: {}", e.getMessage());
            return "";
        }
    }
}

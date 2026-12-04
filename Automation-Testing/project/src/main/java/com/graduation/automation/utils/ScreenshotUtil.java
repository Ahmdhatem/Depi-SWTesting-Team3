package com.graduation.automation.utils;

import com.graduation.automation.config.TestConfig;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    /**
     * Takes one screenshot, saves it as {@code <screenshot.directory>/<name>_<timestamp>.png},
     * and returns it as Base64 so it can also be embedded in the Extent report.
     */
    public static String capture(WebDriver driver, String name) {
        byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

        try {
            Path directory = TestConfig.screenshotDirectory();
            Files.createDirectories(directory);
            Files.write(directory.resolve(name + "_" + System.currentTimeMillis() + ".png"), image);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save screenshot: " + name, e);
        }

        return Base64.getEncoder().encodeToString(image);
    }
}

package com.labsure.qa.utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtils {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {}

    public static Path captureToFile(WebDriver driver, String name) {
        if (driver == null) return null;
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Path.of("screenshots");
            Files.createDirectories(dir);
            String safe = name.replaceAll("[^a-zA-Z0-9_-]", "_");
            Path file = dir.resolve(safe + "_" + LocalDateTime.now().format(FMT) + ".png");
            Files.write(file, png);
            Allure.addAttachment("Screenshot - " + name, "image/png", new ByteArrayInputStream(png), ".png");
            return file;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}

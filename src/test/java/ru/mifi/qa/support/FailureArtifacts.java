package ru.mifi.qa.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;

public final class FailureArtifacts {
    private FailureArtifacts() {}

    public static void capture(WebDriver driver, ITestResult result) {
        if (result.getStatus() != ITestResult.FAILURE || !(driver instanceof TakesScreenshot screen)) {
            return;
        }
        try {
            Path folder = Files.createDirectories(Path.of("target", "failures"));
            String name = result.getName() + "-" + result.getStartMillis();
            Path image = folder.resolve(name + ".png");
            Files.write(image, screen.getScreenshotAs(OutputType.BYTES));
            Reporter.log("Screenshot: " + image, true);
            if (Boolean.getBoolean("debug.source")) {
                Files.writeString(folder.resolve(name + ".txt"), driver.getPageSource());
            }
        } catch (IOException | RuntimeException e) {
            // Отсутствие снимка не должно скрывать исходную причину падения.
            Reporter.log("Could not save diagnostics: " + e.getMessage(), true);
        }
    }
}

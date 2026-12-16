package ru.kobzev.qa.support;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FailureArtifacts {
    private FailureArtifacts() {
    }

    public static void save(WebDriver driver, ITestResult result) {
        String method = result.getTestClass().getRealClass().getSimpleName()
                + "-" + result.getMethod().getMethodName();
        Path root = Path.of(System.getProperty("reports.dir", "target/reports/ide"), "failures");
        Path directory;
        try {
            Files.createDirectories(root);
            directory = Files.createTempDirectory(root, method + "-");
        } catch (IOException error) {
            Reporter.log("Cannot create diagnostic directory: " + error.getMessage(), true);
            return;
        }

        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(directory.resolve("screen.png"), screenshot);
        } catch (IOException | RuntimeException error) {
            Reporter.log("Cannot save screenshot: " + error.getMessage(), true);
        }

        try {
            Files.writeString(directory.resolve("page-source.txt"), driver.getPageSource());
        } catch (IOException | RuntimeException error) {
            Reporter.log("Cannot save page source: " + error.getMessage(), true);
        }
        Reporter.log("Failure artifacts: " + directory.toAbsolutePath(), true);
    }
}

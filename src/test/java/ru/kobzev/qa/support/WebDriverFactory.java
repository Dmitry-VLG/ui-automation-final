package ru.kobzev.qa.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeDriverService;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.File;
import java.util.Locale;

public final class WebDriverFactory {
    private WebDriverFactory() {
    }

    public static WebDriver create() {
        String browser = TestConfig.value("web.browser").toLowerCase(Locale.ROOT);
        String driverPath = TestConfig.value("web.driverPath");
        boolean headless = TestConfig.flag("web.headless");
        return switch (browser) {
            case "chrome" -> chrome(headless, driverPath);
            case "edge" -> edge(headless, driverPath);
            default -> throw new IllegalArgumentException("web.browser must be chrome or edge: " + browser);
        };
    }

    private static WebDriver chrome(boolean headless, String driverPath) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (headless) {
            options.addArguments("--headless=new");
        }
        ChromeDriverService.Builder service = new ChromeDriverService.Builder();
        if (!driverPath.isBlank()) {
            service.usingDriverExecutable(new File(driverPath));
        }
        return new ChromeDriver(service.build(), options);
    }

    private static WebDriver edge(boolean headless, String driverPath) {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--window-size=1440,1000");
        if (headless) {
            options.addArguments("--headless=new");
        }
        EdgeDriverService.Builder service = new EdgeDriverService.Builder();
        if (!driverPath.isBlank()) {
            service.usingDriverExecutable(new File(driverPath));
        }
        return new EdgeDriver(service.build(), options);
    }
}

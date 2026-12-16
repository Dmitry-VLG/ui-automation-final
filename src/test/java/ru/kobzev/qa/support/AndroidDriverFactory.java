package ru.kobzev.qa.support;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public final class AndroidDriverFactory {
    private AndroidDriverFactory() {
    }

    public static AndroidDriver create() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(TestConfig.value("mobile.deviceName"))
                .setAppPackage(TestConfig.value("mobile.appPackage"))
                .setAppActivity(TestConfig.value("mobile.appActivity"))
                .setAppWaitActivity(TestConfig.value("mobile.appWaitActivity"))
                .setAppWaitDuration(Duration.ofSeconds(45))
                .setNoReset(TestConfig.flag("mobile.noReset"))
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Duration.ofMinutes(2));
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);

        String udid = TestConfig.value("mobile.udid");
        if (!udid.isBlank()) {
            options.setUdid(udid);
        }

        String apk = TestConfig.value("mobile.apk");
        if (!apk.isBlank()) {
            Path file = Path.of(apk).toAbsolutePath().normalize();
            if (!Files.isRegularFile(file)) {
                throw new IllegalArgumentException("Wikipedia APK does not exist: " + file);
            }
            options.setApp(file.toString());
        }

        try {
            return new AndroidDriver(URI.create(TestConfig.value("mobile.serverUrl")).toURL(), options);
        } catch (MalformedURLException error) {
            throw new IllegalArgumentException("Invalid mobile.serverUrl", error);
        }
    }
}

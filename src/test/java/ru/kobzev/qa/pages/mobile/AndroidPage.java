package ru.kobzev.qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import ru.kobzev.qa.support.BasePage;
import ru.kobzev.qa.support.TestConfig;

import java.util.Optional;

abstract class AndroidPage extends BasePage {
    protected final AndroidDriver driver;

    protected AndroidPage(AndroidDriver driver) {
        super(driver, TestConfig.seconds("mobile.waitSeconds"));
        this.driver = driver;
        wait.ignoring(StaleElementReferenceException.class);
    }

    protected static By id(String resourceName) {
        return AppiumBy.id(TestConfig.value("mobile.appPackage") + ":id/" + resourceName);
    }

    protected static By exactText(String text) {
        String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"");
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + escaped + "\")");
    }

    protected Optional<WebElement> visibleNow(By locator) {
        return driver.findElements(locator).stream().filter(WebElement::isDisplayed).findFirst();
    }
}

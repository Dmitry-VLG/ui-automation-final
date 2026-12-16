package ru.kobzev.qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Quotes;
import ru.kobzev.qa.support.TestConfig;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public final class ArticleScreen extends AndroidPage {
    private static final String CONTENT_CONTAINER = "page_contents_container";
    private static final By ARTICLE_CONTENTS = id(CONTENT_CONTAINER);
    private static final By LEGACY_TITLE = id("view_page_title_text");
    private static final By YEAR_IN_REVIEW = By.xpath(
            "//*[@content-desc='Explore your Wikipedia Year in Review']");
    private static final By CLOSE_YEAR_IN_REVIEW = By.xpath(
            "//*[@content-desc='Close']/ancestor::*[@clickable='true'][1]");
    private static final int MAX_SWIPES = 12;

    public ArticleScreen(AndroidDriver driver) {
        super(driver);
    }

    public String title(String expectedTitle) {
        wait.withMessage("Article screen did not open")
                .until(current -> {
                    if (visibleNow(YEAR_IN_REVIEW).isPresent()) {
                        visibleNow(CLOSE_YEAR_IN_REVIEW).ifPresent(WebElement::click);
                        return false;
                    }
                    return visibleNow(ARTICLE_CONTENTS).isPresent();
                });
        By articleTitle = articleText(expectedTitle);
        return wait.withMessage("Article title was not visible: " + expectedTitle)
                .until(current -> visibleNow(LEGACY_TITLE)
                        .or(() -> visibleNow(articleTitle))
                        .map(WebElement::getText).filter(text -> !text.isBlank()).orElse(null));
    }

    public String scrollToSection(String sectionTitle) {
        By section = articleText(sectionTitle);
        for (int attempt = 0; attempt <= MAX_SWIPES; attempt++) {
            Rectangle viewport = wait.withMessage("Article content area was not visible while scrolling")
                    .until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_CONTENTS)).getRect();
            Optional<WebElement> heading = visibleNow(section).filter(element -> inside(element, viewport));
            if (heading.isPresent()) {
                return heading.get().getText();
            }
            if (attempt < MAX_SWIPES) {
                swipeUp(viewport);
            }
        }
        throw new TimeoutException(
                "Section '" + sectionTitle + "' was not in the visible article after " + MAX_SWIPES + " swipes");
    }

    private static By articleText(String text) {
        String containerId = TestConfig.value("mobile.appPackage") + ":id/" + CONTENT_CONTAINER;
        return By.xpath("//*[@resource-id=" + Quotes.escape(containerId) + "]"
                + "//*[@text=" + Quotes.escape(text) + "]");
    }

    private static boolean inside(WebElement element, Rectangle viewport) {
        Rectangle bounds = element.getRect();
        int centerY = bounds.y + bounds.height / 2;
        return bounds.height > 0 && centerY > viewport.y && centerY < viewport.y + viewport.height;
    }

    private void swipeUp(Rectangle viewport) {
        int x = viewport.x + viewport.width / 2;
        int startY = viewport.y + viewport.height * 3 / 4;
        int endY = viewport.y + viewport.height / 4;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 0);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(550), PointerInput.Origin.viewport(), x, endY));
        swipe.addAction(new Pause(finger, Duration.ofMillis(100)));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }
}

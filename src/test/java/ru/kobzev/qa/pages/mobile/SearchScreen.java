package ru.kobzev.qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Quotes;
import ru.kobzev.qa.support.TestConfig;

import java.util.Optional;

public final class SearchScreen extends AndroidPage {
    private static final String QUERY_RESOURCE = "search_src_text";
    static final By QUERY = id(QUERY_RESOURCE);
    private static final By CLEAR = id("search_close_btn");
    private static final By LEGACY_RESULT_TITLE = id("page_list_item_title");

    public SearchScreen(AndroidDriver driver) {
        super(driver);
    }

    public boolean isQueryEditable() {
        WebElement field = visible(QUERY);
        return field.isEnabled() && "true".equals(field.getAttribute("focusable"));
    }

    public SearchScreen searchFor(String text) {
        visible(QUERY).sendKeys(text);
        wait.withMessage("Search field did not receive query: " + text)
                .until(current -> text.equals(visibleNow(QUERY).map(WebElement::getText).orElse("")));
        return this;
    }

    public String resultTitle(String expectedTitle) {
        String text = result(expectedTitle).getText().strip();
        // Android may expose the Compose row as one string with title and description.
        return text.startsWith(expectedTitle + ", ") || text.startsWith(expectedTitle + "\n")
                ? text.substring(0, expectedTitle.length()) : text;
    }

    public SearchScreen clearQuery() {
        click(CLEAR);
        wait.withMessage("Clearing the query should restore the input hint and hide the clear button")
                .until(current -> visibleNow(CLEAR).isEmpty() && hasEmptyQuery());
        return this;
    }

    public boolean hasEmptyQuery() {
        return visibleNow(QUERY).map(WebElement::getText)
                .filter(text -> text.isBlank() || "Search Wikipedia".equals(text)).isPresent();
    }

    public ArticleScreen openResult(String title) {
        result(title).click();
        return new ArticleScreen(driver);
    }

    private WebElement result(String expectedTitle) {
        String queryId = TestConfig.value("mobile.appPackage") + ":id/" + QUERY_RESOURCE;
        By displayedTitle = By.xpath("//*[not(@resource-id=" + Quotes.escape(queryId) + ") and ("
                + "@text=" + Quotes.escape(expectedTitle)
                + " or starts-with(@text," + Quotes.escape(expectedTitle + ", ") + ")"
                + " or starts-with(@text," + Quotes.escape(expectedTitle + "\n") + "))]");
        return wait.withMessage("Search result was not displayed: " + expectedTitle).until(current -> {
            Optional<WebElement> legacy = driver.findElements(LEGACY_RESULT_TITLE).stream()
                    .filter(element -> element.isDisplayed() && expectedTitle.equals(element.getText().strip()))
                    .findFirst();
            if (legacy.isPresent()) {
                return legacy.get();
            }
            return visibleNow(displayedTitle).orElse(null);
        });
    }

}

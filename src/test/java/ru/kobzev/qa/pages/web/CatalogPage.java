package ru.kobzev.qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import ru.kobzev.qa.support.BasePage;
import ru.kobzev.qa.support.TestConfig;

import java.util.List;

public final class CatalogPage extends BasePage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By BOOK_LINKS = By.cssSelector("article.product_pod h3 a");
    private static final By CATEGORIES = By.cssSelector(".side_categories a");
    private static final By CURRENT_PAGE = By.cssSelector(".pager .current");
    private static final By NEXT_PAGE = By.cssSelector(".pager .next a");
    private static final By PREVIOUS_PAGE = By.cssSelector(".pager .previous a");
    private static final By RESULT_COUNT = By.cssSelector(".form-horizontal strong:first-of-type");

    private final WebDriver driver;

    public CatalogPage(WebDriver driver) {
        super(driver, TestConfig.seconds("web.waitSeconds"));
        this.driver = driver;
    }

    public CatalogPage open() {
        driver.get(TestConfig.value("web.baseUrl"));
        return this;
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public List<String> bookTitles() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(BOOK_LINKS))
                .stream().map(link -> link.getDomAttribute("title")).toList();
    }

    public int resultCount() {
        return Integer.parseInt(visible(RESULT_COUNT).getText());
    }

    public CatalogPage openCategory(String category) {
        WebElement link = wait.ignoring(StaleElementReferenceException.class).until(current ->
                current.findElements(CATEGORIES).stream()
                        .filter(element -> element.isDisplayed() && category.equals(element.getText()))
                        .findFirst().orElse(null));
        link.click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(HEADING, category));
        return this;
    }

    public String pageIndicator() {
        return visible(CURRENT_PAGE).getText();
    }

    public boolean hasPreviousPage() {
        return !driver.findElements(PREVIOUS_PAGE).isEmpty();
    }

    public CatalogPage nextPage() {
        return changePage(NEXT_PAGE);
    }

    public CatalogPage previousPage() {
        return changePage(PREVIOUS_PAGE);
    }

    public BookPage openBook(String title) {
        WebElement book = wait.ignoring(StaleElementReferenceException.class).until(current ->
                current.findElements(BOOK_LINKS).stream()
                        .filter(link -> link.isDisplayed() && title.equals(link.getDomAttribute("title")))
                        .findFirst().orElse(null));
        book.click();
        return new BookPage(driver);
    }

    private CatalogPage changePage(By link) {
        WebElement indicator = visible(CURRENT_PAGE);
        click(link);
        wait.until(ExpectedConditions.stalenessOf(indicator));
        return this;
    }
}

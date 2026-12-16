package ru.kobzev.qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import ru.kobzev.qa.support.BasePage;
import ru.kobzev.qa.support.TestConfig;

public final class BookPage extends BasePage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By AVAILABILITY = By.cssSelector(".product_main .availability");
    private static final By DESCRIPTION = By.cssSelector("#product_description + p");
    private static final By UPC = By.xpath("//table[contains(@class,'table')]//th[normalize-space()='UPC']/following-sibling::td[1]");
    private static final By CATEGORY_BREADCRUMB = By.cssSelector(".breadcrumb li:nth-child(3) a");
    private static final By HOME_BREADCRUMB = By.cssSelector(".breadcrumb li:first-child a");

    private final WebDriver driver;

    public BookPage(WebDriver driver) {
        super(driver, TestConfig.seconds("web.waitSeconds"));
        this.driver = driver;
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public String price() {
        return visible(PRICE).getText();
    }

    public String availability() {
        return visible(AVAILABILITY).getText();
    }

    public String description() {
        return visible(DESCRIPTION).getText();
    }

    public String upc() {
        return visible(UPC).getText();
    }

    public String category() {
        return visible(CATEGORY_BREADCRUMB).getText();
    }

    public CatalogPage backToCategory() {
        click(CATEGORY_BREADCRUMB);
        return new CatalogPage(driver);
    }

    public CatalogPage backToHome() {
        click(HOME_BREADCRUMB);
        return new CatalogPage(driver);
    }
}

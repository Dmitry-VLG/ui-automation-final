package ru.kobzev.qa.tests.web;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.kobzev.qa.pages.web.BookPage;
import ru.kobzev.qa.pages.web.CatalogPage;
import ru.kobzev.qa.support.TestConfig;
import ru.kobzev.qa.support.UiTest;
import ru.kobzev.qa.support.WebDriverFactory;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public final class CatalogTest extends UiTest<WebDriver> {
    private static final String FEATURED_BOOK = "A Light in the Attic";
    private static final String TRAVEL_BOOK = "It's Only the Himalayas";
    private CatalogPage catalog;

    @BeforeMethod
    public void openCatalog() {
        driver = WebDriverFactory.create();
        driver.manage().timeouts().pageLoadTimeout(TestConfig.seconds("web.pageLoadSeconds"));
        catalog = new CatalogPage(driver).open();
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][] {
                {"Travel", TRAVEL_BOOK},
                {"Mystery", "Sharp Objects"},
                {"Poetry", FEATURED_BOOK}
        };
    }

    @Test(description = "WEB-01: The home page shows the catalogue and its first page of books")
    public void homeShowsCatalog() {
        assertEquals(catalog.heading(), "All products", "Home heading");
        assertEquals(catalog.resultCount(), 1000, "Reported catalogue size");
        List<String> titles = catalog.bookTitles();
        assertEquals(titles.size(), 20, "Number of book cards on the first page");
        assertTrue(titles.contains(FEATURED_BOOK), "The catalogue is missing " + FEATURED_BOOK);
    }

    @Test(dataProvider = "categories", description = "WEB-02: Sidebar categories open their own book lists")
    public void categoryShowsExpectedBook(String category, String expectedBook) {
        CatalogPage listing = catalog.openCategory(category);
        assertEquals(listing.heading(), category, "Category heading");
        assertTrue(listing.bookTitles().contains(expectedBook), "Missing book in " + category + ": " + expectedBook);
    }

    @Test(description = "WEB-03: A book card opens the corresponding product with price and description")
    public void bookCardShowsDetails() {
        BookPage book = catalog.openBook(FEATURED_BOOK);
        assertEquals(book.title(), FEATURED_BOOK, "Product heading");
        assertEquals(book.price(), "\u00a351.77", "Displayed price");
        String availability = book.availability();
        assertTrue(availability.startsWith("In stock"), "Unexpected availability: " + availability);
        assertEquals(book.upc(), "a897fe39b1053632", "Product UPC");
        assertFalse(book.description().isBlank(), "Product description should contain text");
    }

    @Test(description = "WEB-04: The Next link advances to a different catalogue page")
    public void nextPageChangesCatalogResults() {
        List<String> firstPageTitles = catalog.bookTitles();
        CatalogPage secondPage = catalog.nextPage();
        assertEquals(secondPage.pageIndicator(), "Page 2 of 50", "Page navigator");
        List<String> secondPageTitles = secondPage.bookTitles();
        assertEquals(secondPageTitles.get(0), "In Her Wake", "First book on page two");
        assertFalse(secondPageTitles.equals(firstPageTitles), "Pagination should change the displayed books");
    }

    @Test(description = "WEB-05: The Previous link restores the original first page of books")
    public void previousPageRestoresResults() {
        List<String> firstPageTitles = catalog.bookTitles();
        CatalogPage firstPage = catalog.nextPage().previousPage();
        assertEquals(firstPage.pageIndicator(), "Page 1 of 50", "Page navigator after returning");
        assertEquals(firstPage.bookTitles(), firstPageTitles, "Books restored after returning to page one");
        assertFalse(firstPage.hasPreviousPage(), "The first page should have no Previous link");
    }

    @Test(description = "WEB-06: Breadcrumbs from a product lead back to the category and home page")
    public void breadcrumbsReturnToCategoryAndHome() {
        BookPage travelBook = catalog.openCategory("Travel").openBook(TRAVEL_BOOK);
        assertEquals(travelBook.title(), TRAVEL_BOOK, "Opened travel book");
        assertEquals(travelBook.category(), "Travel", "Product category breadcrumb");

        CatalogPage travel = travelBook.backToCategory();
        assertEquals(travel.heading(), "Travel", "Destination of the category breadcrumb");
        assertTrue(travel.bookTitles().contains(TRAVEL_BOOK), "The returned category must contain the same book");

        CatalogPage home = travel.openBook(TRAVEL_BOOK).backToHome();
        assertEquals(home.heading(), "All products", "Destination of the Home breadcrumb");
        assertTrue(home.bookTitles().contains(FEATURED_BOOK), "The home catalogue should be displayed again");
    }
}

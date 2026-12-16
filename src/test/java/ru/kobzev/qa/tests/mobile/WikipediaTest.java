package ru.kobzev.qa.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.kobzev.qa.pages.mobile.ArticleScreen;
import ru.kobzev.qa.pages.mobile.HomeScreen;
import ru.kobzev.qa.pages.mobile.SearchScreen;
import ru.kobzev.qa.support.AndroidDriverFactory;
import ru.kobzev.qa.support.UiTest;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public final class WikipediaTest extends UiTest<AndroidDriver> {
    private HomeScreen home;

    @BeforeMethod
    public void launchWikipedia() {
        driver = AndroidDriverFactory.create();
        home = new HomeScreen(driver);
    }

    @DataProvider
    public Object[][] queries() {
        return new Object[][] {
                {"Ada Lovelace", "Ada Lovelace"},
                {"Marie Curie", "Marie Curie"}
        };
    }

    @Test(description = "AND-01: The home screen opens a search field ready for input")
    public void homeOpensEditableSearch() {
        assertTrue(home.showsSearchEntry(), "Search should be available on the home screen");
        SearchScreen search = home.openSearch();
        assertTrue(search.isQueryEditable(), "The search field should accept input");
        search.searchFor("Mars");
    }

    @Test(dataProvider = "queries", description = "AND-02: Searching for a person shows the exact matching article")
    public void searchShowsRelevantArticle(String query, String expectedTitle) {
        SearchScreen search = home.openSearch().searchFor(query);
        assertEquals(search.resultTitle(expectedTitle), expectedTitle, "Matching result title for " + query);
    }

    @Test(description = "AND-03: Tapping a search result opens the article with the expected title")
    public void opensCorrectArticle() {
        ArticleScreen article = home.openSearch().searchFor("Ada Lovelace").openResult("Ada Lovelace");
        assertEquals(article.title("Ada Lovelace"), "Ada Lovelace", "Opened article title");
    }

    @Test(description = "AND-04: Clearing an existing query allows searching for a different article")
    public void canClearAndReplaceSearchQuery() {
        SearchScreen search = home.openSearch().searchFor("Ada Lovelace");
        assertEquals(search.resultTitle("Ada Lovelace"), "Ada Lovelace", "Result from the original query");
        search.clearQuery();
        assertTrue(search.hasEmptyQuery(), "The query should be empty after clearing");
        assertEquals(search.searchFor("Marie Curie").resultTitle("Marie Curie"),
                "Marie Curie", "Result from the replacement query");
    }

    @Test(description = "AND-05: The Mars article can be scrolled to its Natural history heading")
    public void scrollsArticleToSpecificSection() {
        ArticleScreen article = home.openSearch().searchFor("Mars").openResult("Mars");
        assertEquals(article.title("Mars"), "Mars", "Article to scroll");
        assertEquals(article.scrollToSection("Natural history"), "Natural history", "Visible article section after scrolling");
    }
}

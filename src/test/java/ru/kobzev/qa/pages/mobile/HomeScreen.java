package ru.kobzev.qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.Optional;

public final class HomeScreen extends AndroidPage {
    private static final By LEGACY_SKIP = id("fragment_onboarding_skip_button");
    private static final By LEGACY_DONE = id("fragment_onboarding_done_button");
    private static final By ONBOARDING_FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By PERSONALIZATION_SKIP = exactText("Skip");
    private static final By SEARCH_CONTAINER = id("search_container");
    private static final By SEARCH_CARD = id("search_card");
    private static final By SEARCH_LABEL = exactText("Search Wikipedia");
    private static final By NAV_SEARCH = id("nav_tab_search");
    private static final By SEARCH_WIDGET_PROMPT = exactText("A Faster way to Search");

    public HomeScreen(AndroidDriver driver) {
        super(driver);
    }

    public boolean showsSearchEntry() {
        return wait.withMessage("Wikipedia home screen or first-run onboarding did not load")
                .until(current -> {
                    String activity = driver.currentActivity();
                    if (activity.contains("Personalization")) {
                        visibleNow(PERSONALIZATION_SKIP).ifPresent(WebElement::click);
                    } else if (activity.contains("Onboarding")) {
                        advanceOnboarding();
                    } else if (activity.endsWith("MainActivity")) {
                        return homeSearch().filter(WebElement::isEnabled).isPresent() ? Boolean.TRUE : null;
                    }
                    return null;
                });
    }

    public SearchScreen openSearch() {
        showsSearchEntry();
        Optional<WebElement> search = searchCard();
        if (search.isPresent()) {
            search.get().click();
        } else {
            click(NAV_SEARCH);
            wait.withMessage("Search field was not available from the Search tab").until(current -> {
                if (visibleNow(SEARCH_WIDGET_PROMPT).isPresent()) {
                    driver.navigate().back();
                    return null;
                }
                if (visibleNow(SearchScreen.QUERY).isPresent()) {
                    return Boolean.TRUE;
                }
                if (driver.currentActivity().endsWith("MainActivity")) {
                    searchCard().ifPresent(WebElement::click);
                }
                return null;
            });
        }
        return new SearchScreen(driver);
    }

    private Optional<WebElement> homeSearch() {
        return searchCard().or(() -> visibleNow(NAV_SEARCH));
    }

    private Optional<WebElement> searchCard() {
        return visibleNow(SEARCH_CARD).or(() -> visibleNow(SEARCH_CONTAINER))
                .or(() -> visibleNow(SEARCH_LABEL));
    }

    private void advanceOnboarding() {
        visibleNow(LEGACY_SKIP).or(() -> visibleNow(LEGACY_DONE))
                .or(() -> visibleNow(ONBOARDING_FORWARD))
                .filter(WebElement::isEnabled).ifPresent(WebElement::click);
    }
}

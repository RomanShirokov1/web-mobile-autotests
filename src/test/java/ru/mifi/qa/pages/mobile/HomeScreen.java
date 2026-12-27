package ru.mifi.qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class HomeScreen extends WikipediaScreen {
    private static final By SKIP = id("fragment_onboarding_skip_button");
    private static final By EXPLORE = id("nav_tab_explore");
    private static final By SEARCH = id("search_container");
    private static final By SAVED = id("nav_tab_reading_lists");
    private static final By MAIN_TOOLBAR = id("main_toolbar");
    private static final By TOOLBAR_TITLE = By.className("android.widget.TextView");
    private static final By FILTER_LISTS = id("menu_search_lists");
    private static final By MORE = id("nav_tab_more");
    private static final By SETTINGS = id("main_drawer_settings_container");
    private static final By LANGUAGES = By.xpath("//*[@text='Wikipedia languages']");
    private static final By LANGUAGE_TITLE = id("wiki_language_title");

    public HomeScreen(AndroidDriver driver) {
        super(driver);
    }

    public void openExplore() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(SKIP),
                ExpectedConditions.visibilityOfElementLocated(EXPLORE)));
        if (!driver.findElements(SKIP).isEmpty()) {
            click(SKIP);
        }
        click(EXPLORE);
        visible(SEARCH);
    }

    public SearchScreen openSearch() {
        click(SEARCH);
        return new SearchScreen(driver);
    }

    public String firstLanguage() {
        click(MORE);
        click(SETTINGS);
        click(LANGUAGES);
        return visible(LANGUAGE_TITLE).getText();
    }

    public String openSaved() {
        click(SAVED);
        visible(FILTER_LISTS);
        return visible(MAIN_TOOLBAR).findElement(TOOLBAR_TITLE).getText();
    }

    public boolean isExploreSelected() {
        return visible(EXPLORE).isSelected();
    }
}

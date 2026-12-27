package ru.mifi.qa.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import ru.mifi.qa.pages.mobile.HomeScreen;
import ru.mifi.qa.pages.mobile.SearchScreen;
import ru.mifi.qa.support.Config;
import ru.mifi.qa.support.FailureArtifacts;

import static org.testng.Assert.*;

@Test(groups = "mobile")
public class WikipediaTest {
    private AndroidDriver driver;
    private HomeScreen home;

    @BeforeMethod
    public void launchWikipedia() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setUdid(Config.get("android.udid"))
                .setAppPackage(Config.get("android.package"))
                .setAppActivity(Config.get("android.activity"))
                .setAppWaitActivity(Config.get("android.package") + ".*")
                .setAdbExecTimeout(Duration.ofSeconds(60))
                .setNoReset(true);
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        driver = new AndroidDriver(URI.create(Config.get("appium.url")).toURL(), options);
        home = new HomeScreen(driver);
        home.openExplore();
    }

    @Test(description = "Можно открыть сохранённые статьи и вернуться к ленте")
    public void savedAndExploreTabs() {
        assertEquals(home.openSaved(), "Saved");
        home.openExplore();
        assertTrue(home.isExploreSelected(), "Explore tab is not selected");
    }

    @Test(description = "В настройках первым языком Википедии указан английский")
    public void englishIsPrimaryLanguage() {
        assertEquals(home.firstLanguage(), "English");
    }

    @Test(description = "Поиск находит Землю, очистка возвращает пустую строку")
    public void searchAndClearQuery() {
        SearchScreen search = home.openSearch();
        String empty = search.inputText();
        search.typeQuery("Earth");
        List<String> results = search.resultTitles();
        assertTrue(results.contains("Earth"), "Unexpected results: " + results);
        search.clearQuery();
        assertEquals(search.inputText(), empty, "Search field was not cleared");
    }

    @Test(description = "Из результатов открывается статья с правильным заголовком")
    public void openArticleByExactTitle() {
        SearchScreen search = home.openSearch();
        search.typeQuery("Mars");
        assertEquals(search.openResult("Mars").title(), "Mars");
    }

    @AfterMethod(alwaysRun = true)
    public void closeWikipedia(ITestResult result) {
        if (driver != null) {
            FailureArtifacts.capture(driver, result);
            driver.quit();
            driver = null;
        }
    }
}

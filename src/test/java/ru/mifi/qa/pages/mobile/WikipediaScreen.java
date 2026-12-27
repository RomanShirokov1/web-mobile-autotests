package ru.mifi.qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import ru.mifi.qa.support.Config;
import ru.mifi.qa.support.UiPage;

abstract class WikipediaScreen extends UiPage<AndroidDriver> {
    WikipediaScreen(AndroidDriver driver) {
        super(driver, Config.timeout("mobile.timeout"));
        wait.ignoring(StaleElementReferenceException.class);
    }

    protected static By id(String name) {
        return By.id(Config.get("android.package") + ":id/" + name);
    }
}

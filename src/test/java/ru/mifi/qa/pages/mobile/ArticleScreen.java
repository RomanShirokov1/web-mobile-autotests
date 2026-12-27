package ru.mifi.qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public final class ArticleScreen extends WikipediaScreen {
    private static final By WEB_VIEW = id("page_web_view");
    private static final By HEADING = By.xpath("(//android.webkit.WebView//*[@text!=''])[1]");

    ArticleScreen(AndroidDriver driver) {
        super(driver);
        visible(WEB_VIEW);
    }

    public String title() {
        WebElement heading = visible(HEADING);
        return heading.getText();
    }
}

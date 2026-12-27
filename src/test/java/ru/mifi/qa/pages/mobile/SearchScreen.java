package ru.mifi.qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class SearchScreen extends WikipediaScreen {
    private static final By INPUT = id("search_src_text");
    private static final By RESULT = id("page_list_item_title");
    private static final By CLEAR = id("search_close_btn");

    SearchScreen(AndroidDriver driver) {
        super(driver);
        visible(INPUT);
    }

    public String inputText() {
        return visible(INPUT).getText();
    }

    public void typeQuery(String query) {
        visible(INPUT).sendKeys(query);
    }

    public List<String> resultTitles() {
        visible(RESULT);
        return driver.findElements(RESULT).stream().map(WebElement::getText).toList();
    }

    public void clearQuery() {
        click(CLEAR);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(RESULT));
    }

    public ArticleScreen openResult(String title) {
        WebElement result = wait.withMessage("Missing Wikipedia article: " + title)
                .until(d -> d.findElements(RESULT).stream()
                        .filter(element -> title.equals(element.getText()))
                        .findFirst().orElse(null));
        result.click();
        return new ArticleScreen(driver);
    }
}

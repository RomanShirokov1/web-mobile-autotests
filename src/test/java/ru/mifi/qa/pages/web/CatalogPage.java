package ru.mifi.qa.pages.web;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import ru.mifi.qa.support.Config;
import ru.mifi.qa.support.UiPage;

public final class CatalogPage extends UiPage<WebDriver> {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By COUNT = By.cssSelector("form.form-horizontal strong:first-of-type");
    private static final By BOOKS = By.cssSelector(".product_pod h3 a");
    private static final By PRICE = By.cssSelector(".product_pod .price_color");
    private static final By SIDEBAR = By.cssSelector(".side_categories");
    private static final By PAGE_NUMBER = By.cssSelector(".pager .current");
    private static final By NEXT = By.cssSelector(".pager .next a");
    private static final By PREVIOUS = By.cssSelector(".pager .previous a");

    public CatalogPage(WebDriver driver) {
        super(driver, Config.timeout("web.timeout"));
    }

    public CatalogPage open() {
        driver.get(Config.get("web.url"));
        visible(BOOKS);
        return this;
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public int total() {
        return Integer.parseInt(visible(COUNT).getText());
    }

    public List<String> titles() {
        visible(BOOKS);
        return driver.findElements(BOOKS).stream().map(book -> book.getDomAttribute("title")).toList();
    }

    public String firstPrice() {
        return visible(PRICE).getText();
    }

    public CatalogPage chooseCategory(String category) {
        WebElement oldHeader = visible(HEADING);
        visible(SIDEBAR).findElement(By.linkText(category)).click();
        wait.until(ExpectedConditions.stalenessOf(oldHeader));
        visible(BOOKS);
        return this;
    }

    public BookPage openFirstBook() {
        click(BOOKS);
        return new BookPage(driver);
    }

    public String pageNumber() {
        return visible(PAGE_NUMBER).getText();
    }

    public void next() {
        changePage(NEXT);
    }

    public void previous() {
        changePage(PREVIOUS);
    }

    private void changePage(By link) {
        WebElement oldNumber = visible(PAGE_NUMBER);
        click(link);
        wait.until(ExpectedConditions.stalenessOf(oldNumber));
        visible(BOOKS);
    }
}

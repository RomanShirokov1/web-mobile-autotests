package ru.mifi.qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import ru.mifi.qa.support.Config;
import ru.mifi.qa.support.UiPage;

public final class BookPage extends UiPage<WebDriver> {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By STOCK = By.cssSelector(".product_main .availability");
    private static final By UPC = By.xpath("//table//th[normalize-space()='UPC']/following-sibling::td");
    private static final By CATEGORY = By.cssSelector(".breadcrumb li:nth-last-child(2) a");

    BookPage(WebDriver driver) {
        super(driver, Config.timeout("web.timeout"));
        visible(TITLE);
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public String price() {
        return visible(PRICE).getText();
    }

    public String stock() {
        return visible(STOCK).getText();
    }

    public String upc() {
        return visible(UPC).getText();
    }

    public CatalogPage followCategory() {
        click(CATEGORY);
        return new CatalogPage(driver);
    }
}

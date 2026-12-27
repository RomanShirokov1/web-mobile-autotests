package ru.mifi.qa.tests.web;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.mifi.qa.pages.web.BookPage;
import ru.mifi.qa.pages.web.CatalogPage;
import ru.mifi.qa.support.Config;
import ru.mifi.qa.support.FailureArtifacts;

import static org.testng.Assert.*;

@Test(groups = "web")
public class CatalogTest {
    private WebDriver driver;
    private CatalogPage catalog;

    @BeforeClass
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(Config.get("web.headless"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
    }

    @BeforeMethod
    public void openCatalog() {
        catalog = new CatalogPage(driver).open();
    }

    @Test(description = "Главная страница показывает 20 разных книг из 1000")
    public void catalogShowsFirstTwentyBooks() {
        assertEquals(catalog.heading(), "All products");
        assertEquals(catalog.total(), 1000);
        List<String> titles = catalog.titles();
        assertEquals(titles.size(), 20);
        assertTrue(titles.stream().noneMatch(String::isBlank), "Missing book title");
        assertEquals(new HashSet<>(titles).size(), 20, "Duplicate books on the first page");
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][] {
            {"Travel", 11, "It's Only the Himalayas"},
            {"Poetry", 19, "A Light in the Attic"}
        };
    }

    @Test(dataProvider = "categories", description = "Меню открывает раздел с ожидаемыми книгами")
    public void categoryFiltersBooks(String category, int count, String expectedBook) {
        catalog.chooseCategory(category);
        assertEquals(catalog.heading(), category);
        assertEquals(catalog.total(), count);
        List<String> titles = catalog.titles();
        assertEquals(titles.size(), count);
        assertTrue(titles.contains(expectedBook), "Missing book in " + category + ": " + expectedBook);
    }

    @Test(description = "Вперёд открывает другую подборку, назад восстанавливает первую")
    public void paginationRoundTrip() {
        List<String> first = catalog.titles();
        assertEquals(catalog.pageNumber(), "Page 1 of 50");
        catalog.next();
        assertEquals(catalog.pageNumber(), "Page 2 of 50");
        List<String> second = catalog.titles();
        assertEquals(second.size(), 20);
        assertTrue(second.stream().noneMatch(first::contains), "Repeated books between pages");
        catalog.previous();
        assertEquals(catalog.pageNumber(), "Page 1 of 50");
        assertEquals(catalog.titles(), first, "Book order changed after returning");
    }

    @Test(description = "Карточка сохраняет название и цену, показывает код и остаток")
    public void bookDetailsMatchListing() {
        String title = catalog.titles().get(0);
        String price = catalog.firstPrice();
        BookPage book = catalog.openFirstBook();
        assertEquals(book.title(), title);
        assertEquals(book.price(), price);
        assertEquals(book.upc(), "a897fe39b1053632");
        assertEquals(book.stock(), "In stock (22 available)");
    }

    @Test(description = "Ссылка над карточкой ведёт в категорию этой книги")
    public void breadcrumbReturnsToBookCategory() {
        BookPage book = catalog.openFirstBook();
        String title = book.title();
        CatalogPage category = book.followCategory();
        assertEquals(category.heading(), "Poetry");
        assertTrue(category.titles().contains(title), "Category does not contain " + title);
    }

    @AfterMethod(alwaysRun = true)
    public void captureFailure(ITestResult result) {
        FailureArtifacts.capture(driver, result);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}

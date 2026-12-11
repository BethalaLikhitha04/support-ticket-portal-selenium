package tests;

import java.time.Duration;
import java.util.UUID;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CreateTicketPage;
import pages.TicketDetailPage;
import pages.TicketListPage;

/** End-to-end tests for creating, filtering, updating, and validating tickets. */
public class TicketWorkflowTest {
    private WebDriver driver;
    private String baseUrl;
    private String createdTicketTitle;

    @BeforeMethod
    public void setUp() {
        baseUrl = readSetting("app.url", "APP_URL", "http://127.0.0.1:5000");
        boolean headless = Boolean.parseBoolean(
            readSetting("headless", "HEADLESS", "true")
        );

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
    }

    @Test
    public void createFilterAndUpdateTicket() {
        createdTicketTitle = "Selenium Demo " + UUID.randomUUID();
        CreateTicketPage createPage = new CreateTicketPage(driver);
        createPage.open(baseUrl);
        createPage.createTicket(
            createdTicketTitle,
            "Demo Requester",
            "demo.requester@example.com",
            "Bug",
            "Rohan Verma",
            "High",
            "A fictional Selenium test request."
        );

        Assert.assertTrue(
            driver.findElement(By.tagName("h1")).getText().contains(createdTicketTitle)
        );

        TicketListPage listPage = new TicketListPage(driver);
        listPage.open(baseUrl);
        listPage.filterBy("filter-category", "Bug");
        Assert.assertTrue(listPage.showsTicket(createdTicketTitle));

        listPage.open(baseUrl);
        listPage.filterBy("filter-priority", "High");
        Assert.assertTrue(listPage.showsTicket(createdTicketTitle));

        listPage.openTicket(createdTicketTitle);
        TicketDetailPage detailPage = new TicketDetailPage(driver);
        detailPage.updateStatusAndAssignee("In Progress", "Ananya Rao");
        Assert.assertTrue(detailPage.hasStatus("In Progress"));
        Assert.assertTrue(detailPage.hasAssignee("Ananya Rao"));
    }

    @Test
    public void showsValidationErrorsForMissingAndInvalidFields() {
        CreateTicketPage createPage = new CreateTicketPage(driver);
        createPage.open(baseUrl);
        createPage.submitEmptyForm();
        Assert.assertTrue(createPage.hasRequiredFieldErrors());

        driver.findElement(By.id("requester_name")).sendKeys("Demo Requester");
        driver.findElement(By.id("requester_email")).sendKeys("not-an-email");
        driver.findElement(By.id("title")).sendKeys("Invalid email test");
        driver.findElement(By.id("description")).sendKeys("Fictional validation test.");
        driver.findElement(By.cssSelector(".form button[type='submit']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
            driver -> driver.findElements(By.cssSelector(".error")).size() >= 1
        );
        Assert.assertTrue(createPage.hasInvalidEmailError());
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        if (driver == null) {
            return;
        }

        try {
            if (createdTicketTitle != null) {
                TicketListPage listPage = new TicketListPage(driver);
                listPage.open(baseUrl);
                listPage.openTicket(createdTicketTitle);
                new TicketDetailPage(driver).deleteTicket();
            }
        } finally {
            driver.quit();
        }
    }

    private String readSetting(String propertyName, String environmentName,
                               String defaultValue) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        return defaultValue;
    }
}

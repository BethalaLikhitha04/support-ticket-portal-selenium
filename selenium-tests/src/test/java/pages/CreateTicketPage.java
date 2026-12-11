package pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page object for the ticket creation form. */
public class CreateTicketPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public CreateTicketPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/tickets/new");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("title")));
    }

    public void createTicket(String title, String requesterName, String requesterEmail,
                             String category, String assignee, String priority,
                             String description) {
        driver.findElement(By.id("title")).sendKeys(title);
        driver.findElement(By.id("requester_name")).sendKeys(requesterName);
        driver.findElement(By.id("requester_email")).sendKeys(requesterEmail);
        new Select(driver.findElement(By.id("category"))).selectByVisibleText(category);
        new Select(driver.findElement(By.id("assignee"))).selectByVisibleText(assignee);
        new Select(driver.findElement(By.id("priority"))).selectByVisibleText(priority);
        driver.findElement(By.id("description")).sendKeys(description);
        driver.findElement(By.cssSelector(".form button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/tickets/"));
    }

    public void submitEmptyForm() {
        driver.findElement(By.cssSelector(".form button[type='submit']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".flash-error")));
    }

    public boolean hasRequiredFieldErrors() {
        return wait.until(driver ->
            driver.findElements(By.cssSelector(".error")).size() > 3
        );
    }

    public boolean hasInvalidEmailError() {
        return driver.findElement(By.cssSelector(
            "#requester_email + .error"
        )).isDisplayed();
    }
}

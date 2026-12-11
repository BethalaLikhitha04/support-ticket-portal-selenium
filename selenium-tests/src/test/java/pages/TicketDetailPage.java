package pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page object for ticket status, assignee, and deletion actions. */
public class TicketDetailPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public TicketDetailPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void updateStatusAndAssignee(String status, String assignee) {
        new Select(driver.findElement(By.id("status"))).selectByVisibleText(status);
        new Select(driver.findElement(By.id("assignee"))).selectByVisibleText(assignee);
        driver.findElement(By.cssSelector(".manage-form button[type='submit']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".flash-success")));
    }

    public boolean hasStatus(String status) {
        Select statusSelect = new Select(driver.findElement(By.id("status")));
        return statusSelect.getFirstSelectedOption().getText().equals(status);
    }

    public boolean hasAssignee(String assignee) {
        Select assigneeSelect = new Select(driver.findElement(By.id("assignee")));
        return assigneeSelect.getFirstSelectedOption().getText().equals(assignee);
    }

    public void deleteTicket() {
        driver.findElement(By.cssSelector(".delete-form button[type='submit']")).click();
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
        wait.until(ExpectedConditions.urlContains(baseUrlFromDriver()));
    }

    private String baseUrlFromDriver() {
        String currentUrl = driver.getCurrentUrl();
        int ticketIndex = currentUrl.indexOf("/tickets/");
        return ticketIndex > 0 ? currentUrl.substring(0, ticketIndex) : currentUrl;
    }
}

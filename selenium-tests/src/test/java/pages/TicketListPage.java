package pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page object for ticket list and filter actions. */
public class TicketListPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public TicketListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }

    public void filterBy(String filterId, String value) {
        Select filter = new Select(driver.findElement(By.id(filterId)));
        filter.selectByVisibleText(value);
        driver.findElement(By.cssSelector(".filters button[type='submit']")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".panel")));
    }

    public boolean showsTicket(String title) {
        By ticketLink = By.xpath(
            "//a[contains(@href, '/tickets/') and contains(., " + quote(title) + ")]"
        );
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(ticketLink)).size() > 0;
    }

    public void openTicket(String title) {
        By ticketLink = By.xpath(
            "//a[contains(@href, '/tickets/') and contains(., " + quote(title) + ")]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(ticketLink)).click();
    }

    private String quote(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        return "concat('" + value.replace("'", "', \"'\", '") + "')";
    }
}


package tn.isitcom.devops.functional;

import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskUiE2E {

    @Test
    void shouldCreateTaskThroughWebInterface() throws Exception {

        String seleniumUrl = System.getProperty(
                "selenium.remote-url",
                "http://localhost:4444"
        );

        String applicationUrl = System.getProperty(
                "app.base-url",
                "http://app:8080"
        );

        ChromeOptions options = new ChromeOptions();

        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        WebDriver driver = new RemoteWebDriver(
                URI.create(seleniumUrl).toURL(),
                options
        );

        try {

            WebDriverWait wait = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(20)
            );

            driver.get(applicationUrl);

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("title")
                    )
            );

            String uniqueTitle = "CI Task " +
                    UUID.randomUUID().toString().substring(0, 8);

            driver.findElement(By.id("title"))
                    .sendKeys(uniqueTitle);

            driver.findElement(By.id("description"))
                    .sendKeys("Created by Selenium test");

            driver.findElement(By.id("priority"))
                    .sendKeys("HIGH");

            driver.findElement(By.cssSelector(
                    "#task-form button[type='submit']"
            )).click();

            wait.until(
                    ExpectedConditions.textToBePresentInElementLocated(
                            By.id("task-list"),
                            uniqueTitle
                    )
            );

            String displayedTasks = driver.findElement(
                    By.id("task-list")
            ).getText();

            assertTrue(displayedTasks.contains(uniqueTitle));

        } finally {

            driver.quit();
        }
    }
}

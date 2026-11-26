
package com.facebook.testing;

import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

public class BaseTest {

    protected static WebDriver driver;
    protected WebDriverWait wait;

    protected final By newsFeed =
            By.xpath("//*[@role='feed']");

    protected final By emailField =
            By.name("email");

    protected final By passwordField =
            By.name("pass");

    @BeforeSuite
    public void setUp() {

        ChromeOptions options = new ChromeOptions();

        options.addArguments(
                "--user-data-dir=C:/Selenium/FacebookProfile"
        );

        options.addArguments("--profile-directory=Default");
        options.addArguments("--start-maximized");
        options.addArguments("--no-first-run");
        options.addArguments("--no-default-browser-check");

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(30)
        );

        driver.get("https://www.facebook.com/");

        System.out.println("--------------------------------");
        System.out.println("FACEBOOK TEST SUITE STARTED");
        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Page Title: " + driver.getTitle());
        System.out.println("--------------------------------");

        loginIfNeeded();
    }

    // Detect login page
    protected boolean isLoginPage() {

        try {

            return !driver.findElements(emailField).isEmpty()
                    && !driver.findElements(passwordField).isEmpty();

        } catch (Exception e) {

            return false;
        }
    }

    // Detect logged-in session
    protected boolean isLoggedIn() {

        try {

            By[] indicators = {
                    By.xpath("//*[@role='feed']"),
                    By.xpath("//*[@aria-label='Your profile']"),
                    By.xpath("//*[@aria-label='Account']"),
                    By.xpath("//*[@data-pagelet='ProfileTilesFeed']")
            };

            for (By indicator : indicators) {

                if (!driver.findElements(indicator).isEmpty()) {
                    return true;
                }
            }

            return false;

        } catch (Exception e) {

            return false;
        }
    }

    // Detect Facebook security challenge
    protected boolean isSecurityChallenge() {

        try {

            String url = driver.getCurrentUrl().toLowerCase();

            return url.contains("checkpoint")
                    || url.contains("challenge")
                    || url.contains("two_step_verification")
                    || url.contains("two_factor");

        } catch (Exception e) {

            return false;
        }
    }

    // Open login page
    protected void openLoginPage() {

        driver.get("https://www.facebook.com/login/");

        wait.until(d -> isLoginPage());

        System.out.println("Facebook login page opened.");
    }

    // Verify login page
    protected void requireLoginPage() {

        Assert.assertFalse(
                isSecurityChallenge(),
                "Facebook security verification is active."
        );

        Assert.assertTrue(
                isLoginPage(),
                "Facebook login form is not displayed."
        );
    }

    // Verify logged-in session
    protected void requireLoggedIn() {

        Assert.assertFalse(
                isSecurityChallenge(),
                "Facebook security verification is active."
        );

        Assert.assertTrue(
                isLoggedIn(),
                "Facebook News Feed was not detected. Current URL: "
                        + driver.getCurrentUrl()
        );
    }

    // Save screenshot for debugging
    protected void captureScreenshot() {

        try {

            Files.createDirectories(Paths.get("target"));

            Files.copy(
                    ((TakesScreenshot) driver)
                            .getScreenshotAs(OutputType.FILE)
                            .toPath(),

                    Paths.get("target/facebook-login-debug.png"),

                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println(
                    "Debug screenshot saved: target/facebook-login-debug.png"
            );

        } catch (Exception e) {

            System.out.println(
                    "Could not save debug screenshot: " + e.getMessage()
            );
        }
    }

    // Automatically log in using environment variables
    protected void loginIfNeeded() {

        if (isSecurityChallenge()) {

            Assert.fail(
                    "Facebook security verification detected."
            );
        }

        if (isLoggedIn()) {

            System.out.println(
                    "Existing Facebook session detected."
            );

            return;
        }

        if (!isLoginPage()) {

            try {

                wait.until(d ->
                        isLoggedIn()
                                || isLoginPage()
                                || isSecurityChallenge()
                );

            } catch (TimeoutException e) {

                captureScreenshot();

                Assert.fail(
                        "Facebook login page could not be detected."
                );
            }
        }

        if (isSecurityChallenge()) {

            Assert.fail(
                    "Facebook security verification detected."
            );
        }

        if (isLoggedIn()) {

            System.out.println(
                    "Facebook session is already active."
            );

            return;
        }

        Assert.assertTrue(
                isLoginPage(),
                "Facebook login page could not be detected."
        );

        String email = System.getenv("FB_LOGIN");
        String password = System.getenv("FB_PASSWORD");

        Assert.assertNotNull(
                email,
                "FB_LOGIN environment variable is missing."
        );

        Assert.assertNotNull(
                password,
                "FB_PASSWORD environment variable is missing."
        );

        Assert.assertFalse(
                email.isBlank(),
                "FB_LOGIN is empty."
        );

        Assert.assertFalse(
                password.isBlank(),
                "FB_PASSWORD is empty."
        );

        WebElement emailInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(emailField)
        );

        emailInput.clear();
        emailInput.sendKeys(email);

        WebElement passwordInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(passwordField)
        );

        passwordInput.clear();
        passwordInput.sendKeys(password);

        System.out.println(
                "Login details entered automatically."
        );

        By loginButton = By.xpath(
                "//button[@name='login'] | "
                        + "//div[@role='button'][.//*[normalize-space()='Log in']]"
        );

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(loginButton)
        );

        button.click();

        System.out.println(
                "Facebook login button clicked."
        );

        try {

            wait.until(d ->
                    isLoggedIn()
                            || isSecurityChallenge()
                            || !isLoginPage()
            );

            if (isSecurityChallenge()) {

                captureScreenshot();

                Assert.fail(
                        "Facebook requires additional security verification."
                );
            }

            if (isLoggedIn()) {

                System.out.println(
                        "Facebook login successful."
                );

                return;
            }

            captureScreenshot();

            System.out.println(
                    "Login form is no longer visible."
            );

            System.out.println(
                    "Current URL: " + driver.getCurrentUrl()
            );

            System.out.println(
                    "Page Title: " + driver.getTitle()
            );

            Assert.fail(
                    "Login could not be verified. "
                            + "Check the debug screenshot."
            );

        } catch (TimeoutException e) {

            captureScreenshot();

            System.out.println(
                    "LOGIN VERIFICATION TIMED OUT"
            );

            System.out.println(
                    "Current URL: " + driver.getCurrentUrl()
            );

            System.out.println(
                    "Page Title: " + driver.getTitle()
            );

            Assert.fail(
                    "Facebook login was not verified within 30 seconds."
            );
        }
    }

    // Close browser
    @AfterSuite(alwaysRun = true)
    public void tearDown() {

        if (driver != null) {

            driver.quit();
            driver = null;

            System.out.println("--------------------------------");
            System.out.println("FACEBOOK TEST SUITE FINISHED");
            System.out.println("Browser closed successfully.");
            System.out.println("--------------------------------");
        }
    }
}

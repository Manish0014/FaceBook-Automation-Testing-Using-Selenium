
package com.facebook.testing;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.TimeoutException;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.Test;

public class FacebookLogoutTest extends BaseTest {

    @Test
    public void testFacebookLogout() {

        System.out.println("--------------------------------");
        System.out.println("FACEBOOK LOGOUT TEST STARTED");
        System.out.println("--------------------------------");

        WebDriverWait wait = new WebDriverWait(
            driver,
            Duration.ofSeconds(60)
        );

        // STEP 1: Verify existing login session

        System.out.println("Checking existing Facebook login...");

        Assert.assertTrue(
            isLoggedIn(),
            "User is not logged in. Check BaseTest login setup."
        );

        System.out.println("Facebook login session detected.");

        // STEP 2: Locate profile button

        By profileButton = By.xpath(
            "//*[@aria-label='Your profile' or " +
            "@aria-label='Account' or " +
            "contains(@aria-label,'profile') or " +
            "contains(@aria-label,'Profile')]"
        );

        WebElement profile = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                profileButton
            )
        );

        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});",
            profile
        );

        // STEP 3: Open profile menu

        try {

            wait.until(
                ExpectedConditions.elementToBeClickable(profileButton)
            );

            new Actions(driver)
                .moveToElement(profile)
                .click()
                .perform();

        } catch (Exception e) {

            WebElement freshProfile = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                    profileButton
                )
            );

            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();",
                freshProfile
            );
        }

        System.out.println("Profile menu opened.");

        // STEP 4: Find and click Logout option

        System.out.println("Searching for Logout option...");

        By logoutButton = By.xpath(
            "//*[self::span or self::div or self::a or self::button]" +
            "[normalize-space()='Log out' or " +
            "normalize-space()='Log Out' or " +
            "normalize-space()='Logout' or " +
            "normalize-space()='Log off']" +
            " | //*[@aria-label='Log out' or " +
            "@aria-label='Log Out']"
        );

        try {

            WebElement logout = wait.until(
                ExpectedConditions.elementToBeClickable(
                    logoutButton
                )
            );

            logout.click();

            System.out.println("Logout option clicked.");

        } catch (Exception e) {

            System.out.println("Logout option not found.");

            printVisibleMenuElements();

            takeScreenshot("facebook-menu-debug.png");

            Assert.fail(
                "Could not find or click Logout. " +
                "Check facebook-menu-debug.png."
            );

            return;
        }

        // STEP 5: Handle possible logout confirmation

        System.out.println("Checking logout confirmation...");

        By confirmationButton = By.xpath(
            "//*[@role='button' and " +
            "(normalize-space()='Log out' or " +
            "normalize-space()='Log Out')]" +
            " | //button[normalize-space()='Log out' or " +
            "normalize-space()='Log Out']"
        );

        try {

            WebDriverWait shortWait = new WebDriverWait(
                driver,
                Duration.ofSeconds(5)
            );

            WebElement confirmation = shortWait.until(
                ExpectedConditions.elementToBeClickable(
                    confirmationButton
                )
            );

            confirmation.click();

            System.out.println(
                "Logout confirmation clicked."
            );

        } catch (TimeoutException e) {

            System.out.println(
                "No additional logout confirmation detected."
            );
        }

        // STEP 6: Verify logout

        System.out.println("Verifying Facebook logout...");

        try {

            boolean loggedOut = wait.until(d -> {

                // Check login email field

                boolean emailVisible = d.findElements(
                    By.name("email")
                ).stream().anyMatch(WebElement::isDisplayed);

                // Check login password field

                boolean passwordVisible = d.findElements(
                    By.name("pass")
                ).stream().anyMatch(WebElement::isDisplayed);

                // Check Facebook login URL

                String currentUrl = d.getCurrentUrl()
                    .toLowerCase();

                boolean loginPage =
                    currentUrl.contains("/login") ||
                    currentUrl.contains("logged_out");

                // Check Facebook account chooser screen

                boolean continueVisible = d.findElements(
                    By.xpath(
                        "//*[normalize-space()='Continue']"
                    )
                ).stream().anyMatch(WebElement::isDisplayed);

                boolean anotherProfileVisible = d.findElements(
                    By.xpath(
                        "//*[normalize-space()='Use another profile']"
                    )
                ).stream().anyMatch(WebElement::isDisplayed);

                boolean accountChooser =
                    continueVisible && anotherProfileVisible;

                // Confirm News Feed is no longer visible

                boolean feedNotVisible = d.findElements(
                    By.xpath("//*[@role='feed']")
                ).stream().noneMatch(WebElement::isDisplayed);

                // Logout is verified only when the feed is gone
                // and a logged-out screen is detected.

                return feedNotVisible &&
                    (
                        emailVisible ||
                        passwordVisible ||
                        loginPage ||
                        accountChooser
                    );
            });

            Assert.assertTrue(
                loggedOut,
                "Facebook logout could not be verified."
            );

            System.out.println("--------------------------------");
            System.out.println("FACEBOOK LOGOUT SUCCESSFUL");
            System.out.println(
                "Facebook logged-out screen detected."
            );
            System.out.println("--------------------------------");

            takeScreenshot("facebook-logout-success.png");

        } catch (TimeoutException e) {

            System.out.println("--------------------------------");
            System.out.println("FACEBOOK LOGOUT VERIFICATION FAILED");
            System.out.println("--------------------------------");

            System.out.println(
                "Current URL: " + driver.getCurrentUrl()
            );

            System.out.println(
                "Page Title: " + driver.getTitle()
            );

            takeScreenshot("facebook-logout-debug.png");

            Assert.fail(
                "Facebook logout verification timed out."
            );
        }
    }

    // STEP 7: Print visible menu elements for debugging

    public void printVisibleMenuElements() {

        System.out.println("Visible menu elements:");

        List<WebElement> elements = driver.findElements(
            By.xpath(
                "//*[@role='menuitem' or @role='button']"
            )
        );

        for (WebElement element : elements) {

            if (element.isDisplayed()) {

                System.out.println(
                    "Text: " + element.getText() +
                    " | Label: " +
                    element.getAttribute("aria-label")
                );
            }
        }
    }

    // STEP 8: Screenshot method

    public void takeScreenshot(String fileName) {

        try {

            File source = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.FILE);

            File destination = new File(fileName);

            Files.copy(
                source.toPath(),
                destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println(
                "Screenshot saved: " + fileName
            );

        } catch (IOException e) {

            System.out.println(
                "Screenshot error: " + e.getMessage()
            );
        }
    }
}

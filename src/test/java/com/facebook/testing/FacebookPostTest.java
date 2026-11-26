
package com.facebook.testing;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class FacebookPostTest extends BaseTest {

    // Explicit wait
    private WebDriverWait getWait() {
        return new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // Find a visible post editor
    private WebElement findPostEditor() {

        List<WebElement> editors = driver.findElements(
            By.cssSelector(
                "[contenteditable='true'], textarea, " +
                "input[placeholder], [role='textbox']"
            )
        );

        for (WebElement editor : editors) {

            if (editor.isDisplayed()) {
                return editor;
            }
        }

        return null;
    }

    // Open Facebook post composer
    private WebElement openPostComposer() {

        WebDriverWait wait = getWait();

        // Check whether editor is already open
        WebElement existingEditor = findPostEditor();

        if (existingEditor != null) {
            System.out.println("Post editor is already visible.");
            return existingEditor;
        }

        // Possible composer entry text
        By composerLocator = By.xpath(
            "//*[contains(translate(normalize-space(.), " +
            "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
            "'abcdefghijklmnopqrstuvwxyz'), " +
            "'what') and contains(., 'mind')]"
        );

        // Find and click composer
        WebElement composer = wait.until(
            ExpectedConditions.elementToBeClickable(composerLocator)
        );

        composer.click();

        System.out.println("Clicked Facebook post composer.");

        // Wait for an editor to appear
        try {

            return wait.until(driver -> findPostEditor());

        } catch (TimeoutException e) {

            System.out.println("Post editor not detected.");
            printEditableElements();

            throw new AssertionError(
                "Facebook post editor could not be located. " +
                "Inspect the actual Facebook HTML to identify its locator.",
                e
            );
        }
    }

    // Print Facebook editor and input details
    private void printEditableElements() {

        System.out.println("\n========== EDITABLE ELEMENTS ==========");

        List<WebElement> elements = driver.findElements(
            By.cssSelector(
                "input, textarea, [contenteditable], [role='textbox']"
            )
        );

        if (elements.isEmpty()) {
            System.out.println("No editable elements found.");
        }

        for (WebElement element : elements) {

            System.out.println("Tag: " + element.getTagName());

            System.out.println(
                "Placeholder: " + element.getAttribute("placeholder")
            );

            System.out.println(
                "Role: " + element.getAttribute("role")
            );

            System.out.println(
                "Contenteditable: " +
                element.getAttribute("contenteditable")
            );

            System.out.println(
                "Text: " + element.getText()
            );

            System.out.println(
                "HTML: " + element.getAttribute("outerHTML")
            );

            System.out.println("--------------------------------------");
        }
    }

    // TEST 1: Verify Facebook opens
    @Test
    public void verifyFacebookOpens() {

        Assert.assertTrue(
            driver.getCurrentUrl().contains("facebook.com"),
            "Facebook should open successfully"
        );

        System.out.println("Facebook opened successfully.");
    }

    // TEST 2: Verify page title
    @Test
    public void verifyPageTitle() {

        String title = driver.getTitle();

        Assert.assertTrue(
            title.toLowerCase().contains("facebook"),
            "Facebook page title should be displayed"
        );

        System.out.println("Facebook page title verified.");
    }

    // TEST 3: Verify home navigation
    @Test
    public void verifyHomeNavigation() {

        driver.navigate().to("https://www.facebook.com/");

        getWait().until(
            ExpectedConditions.urlContains("facebook.com")
        );

        Assert.assertTrue(
            driver.getCurrentUrl().contains("facebook.com"),
            "Facebook home page should open"
        );

        System.out.println("Home navigation verified.");
    }

    // TEST 4: Verify post composer opens
    @Test
    public void verifyPostComposerOpens() {

        WebElement editor = openPostComposer();

        Assert.assertTrue(
            editor.isDisplayed(),
            "Post composer should be visible"
        );

        System.out.println("Post composer opened successfully.");
    }

    // TEST 5: Verify post input
    @Test
    public void verifyPostInput() {

        WebElement editor = openPostComposer();

        Assert.assertTrue(
            editor.isDisplayed(),
            "Post input should be displayed"
        );

        System.out.println("Post input verified successfully.");
    }

    // TEST 6: Debug Facebook elements
    @Test
    public void debugEditableElements() {

        System.out.println("Opening Facebook home page...");

        driver.get("https://www.facebook.com/");

        getWait().until(
            ExpectedConditions.urlContains("facebook.com")
        );

        System.out.println("Page title: " + driver.getTitle());

        // Inspect post composer elements
        System.out.println("\n========== POST COMPOSER ELEMENTS ==========");

        List<WebElement> elements = driver.findElements(
            By.xpath(
                "//*[contains(translate(normalize-space(.), " +
                "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                "'abcdefghijklmnopqrstuvwxyz'), 'what') " +
                "or @role='button']"
            )
        );

        for (WebElement element : elements) {

            if (element.isDisplayed()) {

                String text = element.getText();

                if (text != null && !text.trim().isEmpty()) {

                    System.out.println("Tag: " + element.getTagName());
                    System.out.println("Text: " + text);

                    System.out.println(
                        "Role: " + element.getAttribute("role")
                    );

                    System.out.println(
                        "HTML: " + element.getAttribute("outerHTML")
                    );

                    System.out.println("------------------------------");
                }
            }
        }

        // Inspect input elements
        System.out.println("\n========== INPUT ELEMENTS ==========");

        printEditableElements();
    }
}

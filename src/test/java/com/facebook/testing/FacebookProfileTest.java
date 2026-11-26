
package com.facebook.testing;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class FacebookProfileTest extends BaseTest {

    private static final String PROFILE_URL =
            "https://www.facebook.com/me/";

    // Explicit wait
    private WebDriverWait getWait() {
        return new WebDriverWait(
                driver,
                Duration.ofSeconds(20)
        );
    }

    // Open the logged-in user's profile
    private void openProfile() {

        driver.navigate().to(PROFILE_URL);

        getWait().until(
                ExpectedConditions.urlContains("facebook.com")
        );

        System.out.println("Profile URL: " + driver.getCurrentUrl());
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

    // TEST 2: Verify Facebook page title
    @Test
    public void verifyPageTitle() {

        String title = driver.getTitle();

        Assert.assertTrue(
                title.toLowerCase().contains("facebook"),
                "Page title should contain Facebook"
        );

        System.out.println("Facebook title verified: " + title);
    }

    // TEST 3: Verify Facebook domain
    @Test
    public void verifyFacebookDomain() {

        String currentUrl = driver.getCurrentUrl();

        Assert.assertTrue(
                currentUrl.startsWith("https://www.facebook.com/")
                        || currentUrl.startsWith("https://facebook.com/"),
                "Browser should be on Facebook domain"
        );

        System.out.println("Facebook domain verified.");
    }

    // TEST 4: Navigate to logged-in user's profile
    @Test
    public void navigateToProfileUrl() {

        openProfile();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("facebook.com"),
                "Should navigate to Facebook profile"
        );

        System.out.println("Profile navigation completed.");
    }

    // TEST 5: Verify profile main content
    @Test
    public void verifyProfileContent() {

        openProfile();

        WebElement mainContent = getWait().until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@role='main']")
                )
        );

        Assert.assertTrue(
                mainContent.isDisplayed(),
                "Profile main content should be visible"
        );

        System.out.println("Profile main content verified.");
    }

    // TEST 6: Verify profile page is not blank
    @Test
    public void verifyProfilePageNotBlank() {

        openProfile();

        WebElement mainContent = getWait().until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@role='main']")
                )
        );

        String pageText = mainContent.getText();

        Assert.assertFalse(
                pageText.trim().isEmpty(),
                "Profile page should contain visible content"
        );

        System.out.println("Profile page content verified.");
    }

    // TEST 7: Verify profile URL
    @Test
    public void verifyProfileUrl() {

        openProfile();

        String currentUrl = driver.getCurrentUrl();

        Assert.assertTrue(
                currentUrl.contains("facebook.com"),
                "Profile URL should belong to Facebook"
        );

        Assert.assertFalse(
                currentUrl.equals("https://www.facebook.com/"),
                "Should not remain on Facebook homepage"
        );

        System.out.println("Profile URL verified.");
    }
}

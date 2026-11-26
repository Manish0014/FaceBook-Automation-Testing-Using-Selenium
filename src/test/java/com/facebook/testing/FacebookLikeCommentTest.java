
package com.facebook.testing;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FacebookLikeCommentTest extends BaseTest {

    private WebDriverWait getWait() {
        Assert.assertNotNull(driver, "WebDriver is not initialized.");
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void verifyFacebookOpens() {

        Assert.assertTrue(
            driver.getCurrentUrl().contains("facebook.com"),
            "Facebook should open"
        );

        System.out.println("Facebook opened successfully.");
    }

    @Test
    public void verifyPageTitle() {

        Assert.assertTrue(
            driver.getTitle().toLowerCase().contains("facebook"),
            "Page title should contain Facebook"
        );

        System.out.println("Facebook title verified.");
    }

    @Test
    public void verifyAuthenticatedFeed() {

        WebDriverWait wait = getWait();

        // Facebook posts commonly use role='article'.
        List<WebElement> posts = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.xpath("//*[@role='article']")
            )
        );

        Assert.assertTrue(
            posts.size() > 0,
            "At least one Facebook post should be visible"
        );

        System.out.println(
            "Facebook feed verified. Posts found: " + posts.size()
        );
    }

    @Test
    public void verifyLikeButton() {

        WebDriverWait wait = getWait();

        By likeLocator = By.xpath(
            "//*[@role='button' and (" +
            "contains(@aria-label,'Like') or " +
            ".//span[normalize-space()='Like']" +
            ")]"
        );

        WebElement likeButton = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                likeLocator
            )
        );

        Assert.assertTrue(
            likeButton.isDisplayed(),
            "Like button should be displayed"
        );

        System.out.println("Like button verified.");
    }

    @Test
    public void verifyCommentButton() {

        WebDriverWait wait = getWait();

        By commentButtonLocator = By.xpath(
            "//*[@role='button' and (" +
            "contains(@aria-label,'Comment') or " +
            ".//span[normalize-space()='Comment']" +
            ")]"
        );

        WebElement commentButton = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                commentButtonLocator
            )
        );

        Assert.assertTrue(
            commentButton.isDisplayed(),
            "Comment button should be displayed"
        );

        System.out.println("Comment button verified.");
    }

    @Test
    public void verifyCommentInput() {

        WebDriverWait wait = getWait();

        // Locate a visible Comment action.
        By commentButtonLocator = By.xpath(
            "//*[@role='button' and (" +
            "contains(@aria-label,'Comment') or " +
            ".//span[normalize-space()='Comment']" +
            ")]"
        );

        WebElement commentButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                commentButtonLocator
            )
        );

        // Open the comment composer.
        commentButton.click();

        // Find the comment text area after opening it.
        By commentInputLocator = By.cssSelector(
            "[contenteditable='true']"
        );

        WebElement commentInput = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                commentInputLocator
            )
        );

        Assert.assertTrue(
            commentInput.isDisplayed(),
            "Comment input should be displayed"
        );

        System.out.println("Comment input verified.");
    }
}

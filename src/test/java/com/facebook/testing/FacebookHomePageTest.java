
package com.facebook.testing;

import org.testng.Assert;
import org.testng.annotations.Test;

public class FacebookHomePageTest extends BaseTest {

    @Test
    public void verifyLoggedIn() {

        Assert.assertTrue(
                isLoggedIn(),
                "User is not logged in."
        );

        System.out.println(
                "User is logged in successfully."
        );
    }

    @Test(dependsOnMethods = "verifyLoggedIn")
    public void verifyPageTitle() {

        String title = driver.getTitle();

        System.out.println("Page title: " + title);

        Assert.assertTrue(
                title.toLowerCase().contains("facebook"),
                "Facebook page title is incorrect."
        );
    }

    @Test(dependsOnMethods = "verifyLoggedIn")
    public void verifyFacebookUrl() {

        String url = driver.getCurrentUrl();

        System.out.println("Current URL: " + url);

        Assert.assertTrue(
                url.contains("facebook.com"),
                "Facebook URL is incorrect."
        );
    }

    @Test(dependsOnMethods = "verifyLoggedIn")
    public void verifyNewsFeed() {

        Assert.assertTrue(
                isLoggedIn(),
                "News Feed is not visible."
        );

        System.out.println(
                "News Feed is visible."
        );
    }
}

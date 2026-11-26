
package com.facebook.testing;

import org.testng.Assert;
import org.testng.annotations.Test;

public class FacebookLoginTest extends BaseTest {

    @Test
    public void verifyFacebookLogin() {

        System.out.println(
                "Starting Facebook Login Test..."
        );

        Assert.assertTrue(
                isLoggedIn(),
                "Facebook login was not successful."
        );

        System.out.println(
                "Facebook login verified successfully."
        );
    }
}

package com.sdet.api.tests;

import com.sdet.api.base.BaseTest;
import com.sdet.api.data.DataFactory;
import com.sdet.api.models.Booking;
import com.sdet.api.services.Api;
import com.sdet.api.steps.BookingSteps;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** The API must refuse changes from anyone without a valid token. */
public class AuthTest extends BaseTest {

    @DataProvider(name = "badTokens", parallel = true)
    public Object[][] badTokens() {
        return new Object[][]{
                {"no token", null},
                {"made-up token", "invalid123"}
        };
    }

    @Test(dataProvider = "badTokens")
    public void updateIsRefused(String caseName, String token) {
        Booking original = DataFactory.booking().random();
        int id = BookingSteps.create(original).bookingid();

        Api.bookings().withToken(token).update(id, DataFactory.booking().random())
                .then().statusCode(403);
        assertUnchanged(id, original);
    }

    @Test(dataProvider = "badTokens")
    public void deleteIsRefused(String caseName, String token) {
        Booking original = DataFactory.booking().random();
        int id = BookingSteps.create(original).bookingid();

        Api.bookings().withToken(token).delete(id).then().statusCode(403);
        assertUnchanged(id, original);
    }

    /** A 403 is not enough: the data must also be untouched. */
    private static void assertUnchanged(int id, Booking original) {
        Booking saved = Api.bookings().get(id)
                .then().statusCode(200)
                .extract().as(Booking.class);
        Assert.assertEquals(saved, original);
    }
}

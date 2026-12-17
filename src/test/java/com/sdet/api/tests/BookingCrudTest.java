package com.sdet.api.tests;

import com.sdet.api.base.BaseTest;
import com.sdet.api.data.DataFactory;
import com.sdet.api.models.Booking;
import com.sdet.api.models.BookingResponse;
import com.sdet.api.services.Api;
import com.sdet.api.steps.BookingSteps;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingCrudTest extends BaseTest {

    @Test
    public void createReturnsWhatWeSent() {
        Booking sent = DataFactory.booking().random();

        BookingResponse created = Api.bookings().create(sent)
                .then().statusCode(200)
                .extract().as(BookingResponse.class);
        BookingSteps.deleteAfterTest(created.bookingid());

        Assert.assertEquals(created.booking(), sent);
    }

    @Test
    public void getReturnsSavedBooking() {
        Booking sent = DataFactory.booking().random();
        int id = BookingSteps.create(sent).bookingid();

        Booking saved = Api.bookings().get(id)
                .then().statusCode(200)
                .extract().as(Booking.class);

        Assert.assertEquals(saved, sent);
    }

    @Test
    public void updateReplacesBooking() {
        int id = BookingSteps.create(DataFactory.booking().random()).bookingid();
        Booking changed = DataFactory.booking().random();

        Booking updated = Api.bookings().update(id, changed)
                .then().statusCode(200)
                .extract().as(Booking.class);

        Assert.assertEquals(updated, changed);
    }

    @Test
    public void deletedBookingIsGone() {
        int id = BookingSteps.create(DataFactory.booking().random()).bookingid();

        Api.bookings().delete(id).then().statusCode(201);
        Api.bookings().get(id).then().statusCode(404);
    }
}

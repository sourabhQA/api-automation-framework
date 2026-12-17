package com.sdet.api.steps;

import com.sdet.api.base.Cleanup;
import com.sdet.api.models.Booking;
import com.sdet.api.models.BookingResponse;
import com.sdet.api.services.Api;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

/** For tests that need a booking to exist before they start. */
public final class BookingSteps {

    private BookingSteps() {
    }

    public static BookingResponse create(Booking booking) {
        BookingResponse created = Api.bookings().create(booking)
                .then().statusCode(200)
                .extract().as(BookingResponse.class);
        deleteAfterTest(created.bookingid());
        return created;
    }

    /** 201 = deleted now, 405 = the test had already deleted it. */
    public static void deleteAfterTest(int id) {
        Cleanup.add(() -> Api.bookings().delete(id)
                .then().statusCode(anyOf(is(201), is(405))));
    }
}

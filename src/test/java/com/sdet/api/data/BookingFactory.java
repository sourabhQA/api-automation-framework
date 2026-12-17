package com.sdet.api.data;

import com.sdet.api.models.Booking;
import com.sdet.api.models.BookingDates;
import net.datafaker.Faker;

import java.time.LocalDate;

/** Builds valid bookings. */
public final class BookingFactory {

    private final Faker faker;

    BookingFactory(Faker faker) {
        this.faker = faker;
    }

    public Booking random() {
        LocalDate checkin = LocalDate.now().plusDays(faker.number().numberBetween(1, 60));
        LocalDate checkout = checkin.plusDays(faker.number().numberBetween(1, 15));

        return new Booking(
                faker.name().firstName(),
                faker.name().lastName(),
                faker.number().numberBetween(100, 5000),
                faker.bool().bool(),
                new BookingDates(checkin.toString(), checkout.toString()),
                faker.options().option("Breakfast", "Lunch", "Dinner", "Late checkout"));
    }
}
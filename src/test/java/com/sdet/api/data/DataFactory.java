package com.sdet.api.data;

import net.datafaker.Faker;

/** Single entry point for all test data. Safe to use from parallel tests. */
public final class DataFactory {

    // Each thread gets its own Faker, created the first time that thread asks
    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(Faker::new);

    private DataFactory() { }

    public static BookingFactory booking() {
        return new BookingFactory(FAKER.get());
    }
}
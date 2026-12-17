package com.sdet.api.services;

import com.sdet.api.models.Booking;

/** Single entry point for every API. To add one, add a field and a method here. */
public final class Api {

    private static final CrudApi<Booking> BOOKINGS = new CrudApi<>("/booking");

    private Api() {
    }

    public static CrudApi<Booking> bookings() {
        return BOOKINGS;
    }
}

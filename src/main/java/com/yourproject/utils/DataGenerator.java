package com.yourproject.utils;

import com.yourproject.models.Booking;
import com.yourproject.models.BookingDates;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DataGenerator {

    public static Booking generateRandomBooking() {
        BookingDates dates = BookingDates.builder()
                .checkin(LocalDate.now().plusDays(1).format(DateTimeFormatter.ISO_DATE))
                .checkout(LocalDate.now().plusDays(5).format(DateTimeFormatter.ISO_DATE))
                .build();

        return Booking.builder()
                .firstname("John" + System.currentTimeMillis())
                .lastname("Doe" + System.currentTimeMillis())
                .totalprice((int) (Math.random() * 1000))
                .depositpaid(Math.random() > 0.5)
                .bookingdates(dates)
                .additionalneeds("Breakfast")
                .build();
    }

    public static Booking createDefaultBooking() {
        BookingDates dates = BookingDates.builder()
                .checkin("2024-01-01")
                .checkout("2024-01-10")
                .build();

        return Booking.builder()
                .firstname("Jim")
                .lastname("Brown")
                .totalprice(111)
                .depositpaid(true)
                .bookingdates(dates)
                .additionalneeds("Lunch")
                .build();
    }
}

package com.yourproject.tests;

import com.yourproject.base.BaseTest;
import com.yourproject.clients.BookingClient;
import com.yourproject.models.Booking;
import com.yourproject.models.BookingDates;
import com.yourproject.models.BookingResponse;
import com.yourproject.utils.AuthHelper;
import com.yourproject.utils.DataGenerator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static org.testng.Assert.*;
import static io.restassured.RestAssured.given;

@Epic("Booking Management")
@Feature("Update Booking")
public class UpdateBookingTest extends BaseTest {
    private BookingClient bookingClient;
    private String authToken;
    private int createdBookingId;

    @BeforeClass
    public void init() {
        bookingClient = new BookingClient(requestSpec);


        authToken = AuthHelper.getAuthToken(requestSpec);
        assertNotNull(authToken, "Токен не должен быть null");


        Booking testBooking = DataGenerator.createDefaultBooking();
        Response createResponse = bookingClient.createBooking(testBooking);
        createdBookingId = createResponse.as(BookingResponse.class).getBookingid();
    }

    @Test(description = "Полное обновление бронирования (PUT)")
    @Story("Positive scenarios")
    @Severity(SeverityLevel.CRITICAL)
    public void testFullUpdateBooking() {
        Booking updatedBooking = Booking.builder()
                .firstname("UpdatedName")
                .lastname("UpdatedLast")
                .totalprice(999)
                .depositpaid(false)
                .bookingdates(BookingDates.builder()
                        .checkin("2025-01-01")
                        .checkout("2025-01-15")
                        .build())
                .additionalneeds("Dinner")
                .build();

        Response response = bookingClient.updateBooking(createdBookingId, updatedBooking, authToken);

        assertEquals(response.getStatusCode(), 200);

        Booking responseBooking = response.as(Booking.class);
        assertEquals(responseBooking.getFirstname(), updatedBooking.getFirstname());
        assertEquals(responseBooking.getLastname(), updatedBooking.getLastname());
        assertEquals(responseBooking.getTotalprice(), updatedBooking.getTotalprice());
    }

    @Test(description = "Частичное обновление бронирования (PATCH)")
    @Story("Positive scenarios")
    public void testPartialUpdateBooking() {
        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("firstname", "PatchedName");
        partialUpdate.put("totalprice", 777);

        Response response = bookingClient.partialUpdateBooking(createdBookingId, partialUpdate, authToken);

        assertEquals(response.getStatusCode(), 200);

        Booking responseBooking = response.as(Booking.class);
        assertEquals(responseBooking.getFirstname(), "PatchedName");
        assertEquals(responseBooking.getTotalprice(), Integer.valueOf(777));
    }

    @Test(description = "Обновление бронирования без авторизации")
    @Story("Negative scenarios")
    public void testUpdateBookingWithoutAuth() {
        Booking updatedBooking = DataGenerator.generateRandomBooking();

        Response response = given()
                .spec(requestSpec)
                .body(updatedBooking)
                .when()
                .put("/booking/" + createdBookingId);

        assertEquals(response.getStatusCode(), 403, "Ожидается 403 Forbidden");
    }

    @Test(description = "Обновление несуществующего бронирования")
    @Story("Negative scenarios")
    public void testUpdateNonExistentBooking() {
        Booking updatedBooking = DataGenerator.generateRandomBooking();

        Response response = bookingClient.updateBooking(999999999, updatedBooking, authToken);

        assertEquals(response.getStatusCode(), 405, "Ожидается 405 Method Not Allowed");
    }
}

package com.yourproject.clients;

import com.yourproject.models.Booking;
import com.yourproject.models.BookingResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class BookingClient {
    private final RequestSpecification requestSpec;

    public BookingClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    // Create Booking
    public Response createBooking(Booking booking) {
        return given()
                .spec(requestSpec)
                .body(booking)
                .when()
                .post("/booking");
    }

    // Update Booking (требуется авторизация)
    public Response updateBooking(int bookingId, Booking booking, String token) {
        return given()
                .spec(requestSpec)
                .header("Cookie", "token=" + token)
                .body(booking)
                .when()
                .put("/booking/" + bookingId);
    }

    // Partial Update Booking (PATCH)
    public Response partialUpdateBooking(int bookingId, Object partialUpdate, String token) {
        return given()
                .spec(requestSpec)
                .header("Cookie", "token=" + token)
                .body(partialUpdate)
                .when()
                .patch("/booking/" + bookingId);
    }

    // Delete Booking
    public Response deleteBooking(int bookingId, String token) {
        return given()
                .spec(requestSpec)
                .header("Cookie", "token=" + token)
                .when()
                .delete("/booking/" + bookingId);
    }

    // Get All Bookings
    public Response getAllBookings() {
        return given()
                .spec(requestSpec)
                .when()
                .get("/booking");
    }

    // Get Booking by ID
    public Response getBookingById(int bookingId) {
        return given()
                .spec(requestSpec)
                .when()
                .get("/booking/" + bookingId);
    }

    // Get Booking with filters (by name, date, etc.)
    public Response getBookingsWithFilter(String paramName, String paramValue) {
        return given()
                .spec(requestSpec)
                .queryParam(paramName, paramValue)
                .when()
                .get("/booking");
    }

    // Get Booking with multiple filters
    public Response getBookingsWithFilters(String firstname, String lastname, String checkin, String checkout) {
        return given()
                .spec(requestSpec)
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .queryParam("checkin", checkin)
                .queryParam("checkout", checkout)
                .when()
                .get("/booking");
    }

    // Create token for authentication
    public Response createAuthToken(String username, String password) {
        String authBody = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);

        return given()
                .spec(requestSpec)
                .body(authBody)
                .when()
                .post("/auth");
    }
}
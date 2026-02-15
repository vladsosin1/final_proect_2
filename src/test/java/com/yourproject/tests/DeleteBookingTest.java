package com.yourproject.tests;

import com.yourproject.base.BaseTest;
import com.yourproject.clients.BookingClient;
import com.yourproject.models.Booking;
import com.yourproject.models.BookingResponse;
import com.yourproject.utils.AuthHelper;
import com.yourproject.utils.DataGenerator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.*;
import static io.restassured.RestAssured.given;

@Epic("Booking Management")
@Feature("Delete Booking")
public class DeleteBookingTest extends BaseTest {
    private BookingClient bookingClient;
    private String authToken;

    @BeforeClass
    public void init() {
        bookingClient = new BookingClient(requestSpec);
        authToken = AuthHelper.getAuthToken(requestSpec);
    }

    @Test(description = "Успешное удаление бронирования")
    @Story("Positive scenarios")
    @Severity(SeverityLevel.CRITICAL)
    public void testDeleteBooking() {

        Booking newBooking = DataGenerator.generateRandomBooking();
        Response createResponse = bookingClient.createBooking(newBooking);
        int bookingId = createResponse.as(BookingResponse.class).getBookingid();


        Response deleteResponse = bookingClient.deleteBooking(bookingId, authToken);
        assertEquals(deleteResponse.getStatusCode(), 201, "Статус код должен быть 201 Created");


        Response getResponse = bookingClient.getBookingById(bookingId);
        assertEquals(getResponse.getStatusCode(), 404, "Бронирование должно быть недоступно");
    }

    @Test(description = "Удаление бронирования без авторизации")
    @Story("Negative scenarios")
    public void testDeleteBookingWithoutAuth() {

        Booking newBooking = DataGenerator.generateRandomBooking();
        Response createResponse = bookingClient.createBooking(newBooking);
        int bookingId = createResponse.as(BookingResponse.class).getBookingid();


        Response deleteResponse = given()
                .spec(requestSpec)
                .when()
                .delete("/booking/" + bookingId);

        assertEquals(deleteResponse.getStatusCode(), 403, "Ожидается 403 Forbidden");
    }

    @Test(description = "Удаление несуществующего бронирования")
    @Story("Negative scenarios")
    public void testDeleteNonExistentBooking() {
        Response response = bookingClient.deleteBooking(999999999, authToken);

        assertEquals(response.getStatusCode(), 405, "Ожидается 405 Method Not Allowed");
    }

    @Test(description = "Удаление уже удаленного бронирования")
    @Story("Negative scenarios")
    public void testDeleteAlreadyDeletedBooking() {

        Booking newBooking = DataGenerator.generateRandomBooking();
        Response createResponse = bookingClient.createBooking(newBooking);
        int bookingId = createResponse.as(BookingResponse.class).getBookingid();

        bookingClient.deleteBooking(bookingId, authToken);


        Response secondDeleteResponse = bookingClient.deleteBooking(bookingId, authToken);
        assertEquals(secondDeleteResponse.getStatusCode(), 405, "Ожидается 405 Method Not Allowed");
    }
}

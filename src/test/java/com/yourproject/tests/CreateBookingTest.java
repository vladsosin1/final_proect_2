package com.yourproject.tests;

import com.yourproject.base.BaseTest;
import com.yourproject.clients.BookingClient;
import com.yourproject.models.Booking;
import com.yourproject.models.BookingResponse;
import com.yourproject.utils.DataGenerator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import com.yourproject.models.BookingDates;

import static org.testng.Assert.*;
import static io.restassured.RestAssured.given;

@Epic("Booking Management")
@Feature("Create Booking")
public class CreateBookingTest extends BaseTest {
    private BookingClient bookingClient;

    @BeforeClass
    public void init() {
        bookingClient = new BookingClient(requestSpec);
    }

    @Test(description = "Успешное создание бронирования")
    @Story("Positive scenarios")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка создания бронирования с валидными данными")
    public void testCreateBookingSuccess() {
        Booking newBooking = DataGenerator.generateRandomBooking();

        Response response = bookingClient.createBooking(newBooking);

        assertEquals(response.getStatusCode(), 200, "Статус код должен быть 200");

        BookingResponse bookingResponse = response.as(BookingResponse.class);

        assertNotNull(bookingResponse.getBookingid(), "ID бронирования не должен быть null");
        assertTrue(bookingResponse.getBookingid() > 0, "ID бронирования должен быть положительным");

        Booking createdBooking = bookingResponse.getBooking();
        assertEquals(createdBooking.getFirstname(), newBooking.getFirstname());
        assertEquals(createdBooking.getLastname(), newBooking.getLastname());
        assertEquals(createdBooking.getTotalprice(), newBooking.getTotalprice());
        assertEquals(createdBooking.getDepositpaid(), newBooking.getDepositpaid());
        assertEquals(createdBooking.getBookingdates().getCheckin(),
                newBooking.getBookingdates().getCheckin());
        assertEquals(createdBooking.getBookingdates().getCheckout(),
                newBooking.getBookingdates().getCheckout());
    }

    @Test(description = "Создание бронирования с минимальными полями")
    @Story("Positive scenarios")
    public void testCreateBookingWithMinimalData() {
        BookingDates dates = BookingDates.builder()
                .checkin("2024-02-01")
                .checkout("2024-02-02")
                .build();

        Booking minimalBooking = Booking.builder()
                .firstname("Min")
                .lastname("Mal")
                .totalprice(100)
                .depositpaid(false)
                .bookingdates(dates)
                .build();

        Response response = bookingClient.createBooking(minimalBooking);
        assertEquals(response.getStatusCode(), 200);
    }

    @Test(description = "Попытка создания бронирования с пустым телом запроса")
    @Story("Negative scenarios")
    public void testCreateBookingWithEmptyBody() {
        Response response = given()
                .spec(requestSpec)
                .body("")
                .when()
                .post("/booking");

        assertEquals(response.getStatusCode(), 500, "Ожидается ошибка 500 Internal Server Error");
    }
}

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

import java.util.List;
import java.util.Map;

import static org.testng.Assert.*;

@Epic("Booking Management")
@Feature("Get Bookings")
public class GetBookingsTest extends BaseTest {
    private BookingClient bookingClient;
    private int createdBookingId;

    @BeforeClass
    public void init() {
        bookingClient = new BookingClient(requestSpec);


        Booking testBooking = DataGenerator.createDefaultBooking();
        Response createResponse = bookingClient.createBooking(testBooking);
        createdBookingId = createResponse.as(BookingResponse.class).getBookingid();
    }

    @Test(description = "Получение всех бронирований")
    @Story("Positive scenarios")
    @Severity(SeverityLevel.NORMAL)
    public void testGetAllBookings() {
        Response response = bookingClient.getAllBookings();

        assertEquals(response.getStatusCode(), 200);

        List<Integer> bookingIds = response.jsonPath().getList("bookingid");
        assertNotNull(bookingIds, "Список ID не должен быть пустым");
        assertTrue(bookingIds.size() > 0, "Должен быть хотя бы один элемент");
    }

    @Test(description = "Получение бронирования по существующему ID")
    @Story("Positive scenarios")
    public void testGetBookingById() {
        Response response = bookingClient.getBookingById(createdBookingId);

        assertEquals(response.getStatusCode(), 200);

        Booking booking = response.as(Booking.class);
        assertNotNull(booking.getFirstname());
        assertNotNull(booking.getLastname());
    }

    @Test(description = "Получение бронирования по несуществующему ID")
    @Story("Negative scenarios")
    public void testGetBookingByInvalidId() {
        Response response = bookingClient.getBookingById(999999999);

        assertEquals(response.getStatusCode(), 404, "Ожидается 404 Not Found");
    }

    @Test(description = "Фильтрация бронирований по имени")
    @Story("Filtering scenarios")
    public void testFilterBookingsByFirstName() {
        Response response = bookingClient.getBookingsWithFilter("firstname", "Jim");

        assertEquals(response.getStatusCode(), 200);

        List<Map<String, Object>> bookings = response.jsonPath().getList("$");

    }

    @Test(description = "Фильтрация бронирований по дате")
    @Story("Filtering scenarios")
    public void testFilterBookingsByDate() {
        Response response = bookingClient.getBookingsWithFilter("checkin", "2024-01-01");

        assertEquals(response.getStatusCode(), 200);
    }
}

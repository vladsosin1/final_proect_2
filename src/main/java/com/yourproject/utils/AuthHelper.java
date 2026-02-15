package com.yourproject.utils;

import com.yourproject.clients.BookingClient;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class AuthHelper {
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "password123";

    public static String getAuthToken(RequestSpecification requestSpec) {
        BookingClient client = new BookingClient(requestSpec);
        Response response = client.createAuthToken(USERNAME, PASSWORD);

        String token = response.jsonPath().getString("token");
        if (token == null) {
            throw new RuntimeException("Не удалось получить токен! Ответ: " + response.asString());
        }
        return token;
    }
}
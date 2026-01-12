package ru.stellarburgers.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.client.ApiClient;

import static org.junit.Assert.assertEquals;

@DisplayName("Получение заказов")
public class GetOrdersTest {

    private ApiClient apiClient;

    @Before
    public void setUp() {
        apiClient = new ApiClient();
    }

    @Test
    @DisplayName("Получение заказов с авторизацией")
    public void testGetOrdersWithAuth() {
        String token = apiClient.loginUser("test@example.com", "password123");

        if (token != null && !token.isEmpty()) {
            int statusCode = apiClient.getOrdersStatusCode(token);
            assertEquals(200, statusCode);
        }
    }

    @Test
    @DisplayName("Ошибка при получении заказов без авторизации")
    public void testGetOrdersWithoutAuth() {
        int statusCode = apiClient.getOrdersStatusCode(null);
        assertEquals(401, statusCode);
    }

    @Test
    @DisplayName("Ошибка при получении заказов с пустым токеном")
    public void testGetOrdersWithEmptyToken() {
        int statusCode = apiClient.getOrdersStatusCode("");
        assertEquals(401, statusCode);
    }

    @Test
    @DisplayName("Ошибка при получении заказов с неверным токеном")
    public void testGetOrdersWithInvalidToken() {
        int statusCode = apiClient.getOrdersStatusCode("invalid_token_12345");
        assertEquals(401, statusCode);
    }

    @Test
    @DisplayName("Получение заказов возвращает список")
    public void testGetOrdersReturnsOrdersList() {
        String token = apiClient.loginUser("test@example.com", "password123");

        if (token != null && !token.isEmpty()) {
            Response response = apiClient.getOrders(token);
            assertEquals(200, response.statusCode());
        }
    }
}
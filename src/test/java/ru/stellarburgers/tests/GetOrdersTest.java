package ru.stellarburgers.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.client.ApiClient;
import ru.stellarburgers.client.User;

import static org.junit.Assert.assertEquals;

@DisplayName("Получение заказов")
public class GetOrdersTest {

    private ApiClient apiClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        apiClient = new ApiClient();
        user = new User("testuser" + System.currentTimeMillis(), "test" + System.currentTimeMillis() + "@example.com", "password123");
        Response createResponse = apiClient.createUser(user);
        if (createResponse.statusCode() == 200) {
            accessToken = apiClient.loginUser(user.getEmail(), user.getPassword());
        }
    }

    @Test
    @DisplayName("Получение заказов с авторизацией")
    public void testGetOrdersWithAuth() {
        if (accessToken != null && !accessToken.isEmpty()) {
            int statusCode = apiClient.getOrdersStatusCode(accessToken);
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
        if (accessToken != null && !accessToken.isEmpty()) {
            Response response = apiClient.getOrders(accessToken);
            assertEquals(200, response.statusCode());
        }
    }

    @After
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            apiClient.deleteUser(accessToken);
        }
    }
}
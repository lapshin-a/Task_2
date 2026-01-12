package ru.stellarburgers.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.client.ApiClient;
import ru.stellarburgers.client.Order;

import java.util.List;

import static org.junit.Assert.assertEquals;

@DisplayName("Создание заказа")
public class CreateOrderTest {

    private ApiClient apiClient;
    private List<String> ingredients;

    @Before
    public void setUp() {
        apiClient = new ApiClient();
        ingredients = apiClient.getIngredientsIds();
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами без авторизации")
    public void testCreateOrderWithoutAuthWithIngredients() {
        if (ingredients != null && !ingredients.isEmpty()) {
            Order order = new Order();
            order.setIngredients(ingredients.subList(0, Math.min(2, ingredients.size())));

            int statusCode = apiClient.createOrderStatusCode(order, null);
            assertEquals(200, statusCode);
        }
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов без авторизации")
    public void testCreateOrderWithoutAuthWithoutIngredients() {
        Order order = new Order();
        order.setIngredients(null);

        Response response = apiClient.createOrder(order, null);
        assertEquals(400, response.statusCode());
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами с авторизацией")
    public void testCreateOrderWithAuthWithIngredients() {
        String token = apiClient.loginUser("test@example.com", "password123");

        if (ingredients != null && !ingredients.isEmpty()) {
            Order order = new Order();
            order.setIngredients(ingredients.subList(0, Math.min(2, ingredients.size())));

            Response response = apiClient.createOrder(order, token);
            assertEquals(200, response.statusCode());
        }
    }

    @Test
    @DisplayName("Создание заказа с пустым списком ингредиентов")
    public void testCreateOrderWithEmptyIngredients() {
        Order order = new Order();
        order.setIngredients(List.of());

        Response response = apiClient.createOrder(order, null);
        assertEquals(400, response.statusCode());
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента возвращает ошибку")
    public void testCreateOrderWithInvalidIngredientHash() {
        Order order = new Order();
        order.setIngredients(List.of("invalid_hash_12345"));

        Response response = apiClient.createOrder(order, null);
        assertEquals(500, response.statusCode());
    }
}
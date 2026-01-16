package ru.stellarburgers.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.client.ApiClient;
import ru.stellarburgers.client.Order;
import ru.stellarburgers.client.User;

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

            int createOrderStatusCode = apiClient.createOrderStatusCode(order, null);
            assertEquals(200, createOrderStatusCode);
        }
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов без авторизации")
    public void testCreateOrderWithoutAuthWithoutIngredients() {
        Order order = new Order();
        order.setIngredients(null);

        Response createOrderWithoutIngredientsResponse = apiClient.createOrder(order, null);
        assertEquals(400, createOrderWithoutIngredientsResponse.statusCode());
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами с авторизацией")
    public void testCreateOrderWithAuthWithIngredients() {
        User user = new User("testuser" + System.currentTimeMillis(), "test" + System.currentTimeMillis() + "@example.com", "password123");
        Response createUserResponse = apiClient.createUser(user);
        assertEquals(200, createUserResponse.statusCode());
        
        String token = apiClient.loginUser(user.getEmail(), user.getPassword());

        if (ingredients != null && !ingredients.isEmpty()) {
            Order order = new Order();
            order.setIngredients(ingredients.subList(0, Math.min(2, ingredients.size())));

            Response createOrderWithAuthResponse = apiClient.createOrder(order, token);
            assertEquals(200, createOrderWithAuthResponse.statusCode());
        }
        
        apiClient.deleteUser(token);
    }

    @Test
    @DisplayName("Создание заказа с пустым списком ингредиентов")
    public void testCreateOrderWithEmptyIngredients() {
        Order order = new Order();
        order.setIngredients(List.of());

        Response createOrderWithEmptyIngredientsResponse = apiClient.createOrder(order, null);
        assertEquals(400, createOrderWithEmptyIngredientsResponse.statusCode());
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента возвращает ошибку")
    public void testCreateOrderWithInvalidIngredientHash() {
        Order order = new Order();
        order.setIngredients(List.of("invalid_hash_12345"));

        Response createOrderWithInvalidHashResponse = apiClient.createOrder(order, null);
        assertEquals(500, createOrderWithInvalidHashResponse.statusCode());
    }
}
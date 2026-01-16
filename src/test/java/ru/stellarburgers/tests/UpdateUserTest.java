package ru.stellarburgers.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.client.ApiClient;
import ru.stellarburgers.client.User;

import static org.junit.Assert.assertEquals;

@DisplayName("Обновление пользователя")
public class UpdateUserTest {

    private ApiClient apiClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        apiClient = new ApiClient();
        user = new User("testuser" + System.currentTimeMillis(), "test" + System.currentTimeMillis() + "@example.com", "password123");
        Response createResponse = apiClient.createUser(user);
        assertEquals(200, createResponse.statusCode());
        accessToken = apiClient.loginUser(user.getEmail(), user.getPassword());
    }

    @After
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            apiClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Обновление email пользователя")
    public void testUpdateUserEmail() {
        String newEmail = "newemail" + System.currentTimeMillis() + "@example.com";
        user.setEmail(newEmail);

        Response response = apiClient.updateUser(user, accessToken);
        assertEquals(200, response.statusCode());
    }

    @Test
    @DisplayName("Обновление пароля пользователя")
    public void testUpdateUserPassword() {
        user.setPassword("newpassword123");

        Response response = apiClient.updateUser(user, accessToken);
        assertEquals(200, response.statusCode());
    }

    @Test
    @DisplayName("Обновление имени пользователя")
    public void testUpdateUserName() {
        user.setName("NewName");

        Response response = apiClient.updateUser(user, accessToken);
        assertEquals(200, response.statusCode());
    }

    @Test
    @DisplayName("Ошибка при обновлении без авторизации")
    public void testUpdateUserWithoutAuth() {
        // Проверяем что токен null, тогда не отправляем запрос с null header
        if (accessToken != null) {
            apiClient.deleteUser(accessToken);
        }

        // Создаем нового пользователя
        User newUser = new User("testuser" + System.currentTimeMillis(), "test" + System.currentTimeMillis() + "@example.com", "password123");
        apiClient.createUser(newUser);

        // Пытаемся обновить без токена - ожидаем 401
        Response response = apiClient.updateUser(newUser, null);
        assertEquals(401, response.statusCode());
    }

    @Test
    @DisplayName("Ошибка при обновлении с пустым токеном")
    public void testUpdateUserWithEmptyToken() {
        User newUser = new User("testuser" + System.currentTimeMillis(), "test" + System.currentTimeMillis() + "@example.com", "password123");
        apiClient.createUser(newUser);

        Response response = apiClient.updateUser(newUser, "");
        assertEquals(401, response.statusCode());
    }

    @Test
    @DisplayName("Ошибка при обновлении с неверным токеном")
    public void testUpdateUserWithInvalidToken() {
        Response response = apiClient.updateUser(user, "invalid_token_12345");
        assertEquals(401, response.statusCode());
    }
}
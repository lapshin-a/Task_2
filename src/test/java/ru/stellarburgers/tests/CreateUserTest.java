package ru.stellarburgers.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.client.ApiClient;
import ru.stellarburgers.client.User;

import static org.junit.Assert.assertEquals;

@DisplayName("Создание пользователя")
public class CreateUserTest {

    private ApiClient apiClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        apiClient = new ApiClient();
        user = new User("testuser" + System.currentTimeMillis(), "test" + System.currentTimeMillis() + "@example.com", "password123");
    }

    @After
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            apiClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Пользователь может быть создан")
    public void testCreateUniqueUser() {
        Response createResponse = apiClient.createUser(user);
        assertEquals(200, createResponse.statusCode());
        accessToken = apiClient.loginUser(user.getEmail(), user.getPassword());
    }

    @Test
    @DisplayName("Нельзя создать дублирующегося пользователя")
    public void testCreateDuplicateUser() {
        Response firstCreateResponse = apiClient.createUser(user);
        assertEquals(200, firstCreateResponse.statusCode());
        accessToken = apiClient.loginUser(user.getEmail(), user.getPassword());

        Response secondCreateResponse = apiClient.createUser(user);
        assertEquals(403, secondCreateResponse.statusCode());
    }

    @Test
    @DisplayName("Ошибка при создании без email")
    public void testCreateUserWithoutEmail() {
        user.setEmail(null);
        Response response = apiClient.createUser(user);
        assertEquals(403, response.statusCode());
    }

    @Test
    @DisplayName("Ошибка при создании без пароля")
    public void testCreateUserWithoutPassword() {
        user.setPassword(null);
        Response response = apiClient.createUser(user);
        assertEquals(403, response.statusCode());
    }

    @Test
    @DisplayName("Ошибка при создании без имени")
    public void testCreateUserWithoutName() {
        user.setName(null);
        Response response = apiClient.createUser(user);
        assertEquals(403, response.statusCode());
    }
}
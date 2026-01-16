package ru.stellarburgers.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.client.ApiClient;
import ru.stellarburgers.client.User;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@DisplayName("Логин пользователя")
public class LoginUserTest {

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
    @DisplayName("Успешный логин пользователя")
    public void testLoginWithCorrectCredentials() {
        Response createResponse = apiClient.createUser(user);
        assertEquals(200, createResponse.statusCode());
        
        accessToken = apiClient.loginUser(user.getEmail(), user.getPassword());
        assertNotNull(accessToken);
    }

    @Test
    @DisplayName("Ошибка при неверном пароле")
    public void testLoginWithWrongPassword() {
        String wrongToken = apiClient.loginUser(user.getEmail(), "wrongpassword");
        assertEquals(null, wrongToken);
    }

    @Test
    @DisplayName("Ошибка при неверном email")
    public void testLoginWithWrongEmail() {
        String wrongToken = apiClient.loginUser("wrong@example.com", user.getPassword());
        assertEquals(null, wrongToken);
    }

    @Test
    @DisplayName("Ошибка при пустом пароле")
    public void testLoginWithEmptyPassword() {
        String wrongToken = apiClient.loginUser(user.getEmail(), "");
        assertEquals(null, wrongToken);
    }

    @Test
    @DisplayName("Ошибка при пустом email")
    public void testLoginWithEmptyEmail() {
        String wrongToken = apiClient.loginUser("", user.getPassword());
        assertEquals(null, wrongToken);
    }
}
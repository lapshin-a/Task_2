package ru.stellarburgers.client;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ApiClient {

    private static final String BASE_URL = "https://stellarburgers.education-services.ru/api";

    // User endpoints
    private static final String USER_REGISTER_ENDPOINT = "/auth/register";
    private static final String USER_LOGIN_ENDPOINT = "/auth/login";
    private static final String USER_ENDPOINT = "/auth/user";

    // Ingredients endpoint
    private static final String INGREDIENTS_ENDPOINT = "/ingredients";

    // Orders endpoints
    private static final String ORDERS_ENDPOINT = "/orders";

    static {
        RestAssured.baseURI = BASE_URL;
    }

    // ==================== ПОЛЬЗОВАТЕЛЬ ====================

    /**
     * Создать нового пользователя
     */
    public Response createUser(User user) {
        return given()
                .header("Content-Type", "application/json")
                .body(user)
                .when()
                .post(USER_REGISTER_ENDPOINT);
    }

    /**
     * Логин пользователя по email и пароль - возвращает accessToken
     */
    public String loginUser(String email, String password) {
        Response response = given()
                .header("Content-Type", "application/json")
                .body(new LoginRequest(email, password))
                .when()
                .post(USER_LOGIN_ENDPOINT);

        if (response.statusCode() == 200) {
            return response.jsonPath().getString("accessToken");
        }
        return null;
    }

    /**
     * Логин пользователя через объект User - возвращает accessToken
     */
    public String loginUser(User user) {
        return loginUser(user.getEmail(), user.getPassword());
    }

    /**
     * Получить информацию о пользователе
     */
    public Response getUser(String accessToken) {
        return given()
                .header("Content-Type", "application/json")
                .header("Authorization", accessToken)
                .when()
                .get(USER_ENDPOINT);
    }

    /**
     * Обновить информацию о пользователе
     */
    public Response updateUser(User user, String accessToken) {
        if (accessToken == null || accessToken.isEmpty()) {
            return given()
                    .header("Content-Type", "application/json")
                    .body(user)
                    .when()
                    .patch(USER_ENDPOINT);
        } else {
            return given()
                    .header("Content-Type", "application/json")
                    .header("Authorization", accessToken)
                    .body(user)
                    .when()
                    .patch(USER_ENDPOINT);
        }
    }

    /**
     * Удалить пользователя
     */
    public Response deleteUser(String accessToken) {
        if (accessToken == null || accessToken.isEmpty()) {
            return null;
        }
        return given()
                .header("Content-Type", "application/json")
                .header("Authorization", accessToken)
                .when()
                .delete(USER_ENDPOINT);
    }

    // ==================== ИНГРЕДИЕНТЫ ====================

    /**
     * Получить список всех ингредиентов
     */
    public Response getIngredients() {
        return given()
                .header("Content-Type", "application/json")
                .when()
                .get(INGREDIENTS_ENDPOINT);
    }

    /**
     * Получить список ингредиентов по ID
     */
    public java.util.List<String> getIngredientsIds() {
        Response response = getIngredients();
        if (response.statusCode() == 200) {
            return response.jsonPath().getList("data._id");
        }
        return null;
    }

    // ==================== ЗАКАЗЫ ====================

    /**
     * Создать заказ
     */
    public Response createOrder(Order order, String accessToken) {
        if (accessToken == null || accessToken.isEmpty()) {
            return given()
                    .header("Content-Type", "application/json")
                    .body(order)
                    .when()
                    .post(ORDERS_ENDPOINT);
        } else {
            return given()
                    .header("Content-Type", "application/json")
                    .header("Authorization", accessToken)
                    .body(order)
                    .when()
                    .post(ORDERS_ENDPOINT);
        }
    }

    /**
     * Получить статус код при создании заказа
     */
    public int createOrderStatusCode(Order order, String accessToken) {
        return createOrder(order, accessToken).statusCode();
    }

    /**
     * Получить список заказов пользователя
     */
    public Response getOrders(String accessToken) {
        if (accessToken == null || accessToken.isEmpty()) {
            return given()
                    .header("Content-Type", "application/json")
                    .when()
                    .get(ORDERS_ENDPOINT);
        } else {
            return given()
                    .header("Content-Type", "application/json")
                    .header("Authorization", accessToken)
                    .when()
                    .get(ORDERS_ENDPOINT);
        }
    }

    /**
     * Получить статус код при получении заказов
     */
    public int getOrdersStatusCode(String accessToken) {
        Response response = getOrders(accessToken);
        if (response != null) {
            return response.statusCode();
        }
        return 400;
    }

    /**
     * Получить заказ по номеру трека
     */
    public Response getOrderByTrack(Integer track, String accessToken) {
        if (accessToken == null || accessToken.isEmpty()) {
            return given()
                    .header("Content-Type", "application/json")
                    .when()
                    .get(ORDERS_ENDPOINT + "/" + track);
        } else {
            return given()
                    .header("Content-Type", "application/json")
                    .header("Authorization", accessToken)
                    .when()
                    .get(ORDERS_ENDPOINT + "/" + track);
        }
    }

    /**
     * Получить статус код при получении заказа по номеру трека
     */
    public int getOrderByTrackStatusCode(Integer track, String accessToken) {
        Response response = getOrderByTrack(track, accessToken);
        if (response != null) {
            return response.statusCode();
        }
        return 400;
    }
}
package com.labsure.qa.api;

import com.labsure.qa.config.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

public final class ApiClient {

    private ApiClient() {}

    public static RequestSpecification baseSpec() {
        return RestAssured.given()
                .baseUri(ConfigManager.apiBaseUrl())
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    public static RequestSpecification authSpec(String token) {
        return baseSpec().header("Authorization", "Bearer " + token);
    }

    public static String loginAndGetToken(String username, String password) {
        Response res = baseSpec()
                .body(Map.of("username", username, "password", password))
                .post("/auth/login");
        if (res.statusCode() != 200) {
            throw new IllegalStateException("Login failed for " + username + " with status " + res.statusCode() + ": " + res.asString());
        }
        return res.jsonPath().getString("token");
    }
}

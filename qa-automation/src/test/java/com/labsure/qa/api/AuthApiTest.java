package com.labsure.qa.api;

import com.labsure.qa.config.ConfigManager;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

@Feature("API Authentication & Session")
public class AuthApiTest {

    @Test(groups = {"api", "smoke"})
    public void testHealthEndpointReturnsUpWithinSla() {
        ApiClient.baseSpec()
                .when().get("/health")
                .then()
                .statusCode(200)
                .time(lessThan(3000L))
                .body("status", equalTo("UP"));
    }

    @Test(groups = {"api", "smoke"})
    public void testValidLoginMatchesJsonSchema() {
        ApiClient.baseSpec()
                .body(Map.of("username", ConfigManager.adminUser(), "password", ConfigManager.adminPass()))
                .when().post("/auth/login")
                .then()
                .statusCode(200)
                .time(lessThan(3000L))
                .body(matchesJsonSchemaInClasspath("schemas/login-response-schema.json"))
                .body("user.roles", hasItem("ADMIN"));
    }

    @Test(groups = {"api", "security"})
    public void testInvalidPasswordReturns401AndMatchesErrorSchema() {
        ApiClient.baseSpec()
                .body(Map.of("username", ConfigManager.adminUser(), "password", "Wrong!Pass123"))
                .when().post("/auth/login")
                .then()
                .statusCode(401)
                .body(matchesJsonSchemaInClasspath("schemas/api-error-schema.json"));
    }

    @Test(groups = {"api"})
    public void testMissingCredentialsReturn400ValidationError() {
        ApiClient.baseSpec()
                .body(Map.of("username", "", "password", ""))
                .when().post("/auth/login")
                .then()
                .statusCode(400)
                .body("validationErrors", notNullValue());
    }

    @Test(groups = {"api", "security"})
    public void testLogoutRevokesBearerToken() {
        String token = ApiClient.loginAndGetToken(ConfigManager.viewerUser(), ConfigManager.viewerPass());
        ApiClient.authSpec(token).get("/auth/me").then().statusCode(200);

        Response logout = ApiClient.authSpec(token).post("/auth/logout");
        logout.then().statusCode(200);

        ApiClient.authSpec(token).get("/auth/me").then().statusCode(401);
    }
}

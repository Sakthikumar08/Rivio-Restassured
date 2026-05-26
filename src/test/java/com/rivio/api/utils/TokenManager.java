package com.rivio.api.utils;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class TokenManager {

    private static final Map<String, String> tokenCache = new HashMap<>();
    private static final String BASE_URL = "https://riviobackendspringboot-production-a9df.up.railway.app/api";

    public static String getAdminToken() {
        return getToken("admin@rivio.com", "password");
    }

    public static String getHrToken() {
        return getToken("hr@rivio.com", "password");
    }

    public static String getManagerToken() {
        return getToken("manager@rivio.com", "password");
    }

    public static String getPayrollToken() {
        return getToken("payroll@rivio.com", "password");
    }

    public static String getEmployeeToken() {
        return getToken("employee@rivio.com", "password");
    }

    private static synchronized String getToken(String email, String password) {
        if (tokenCache.containsKey(email)) {
            return tokenCache.get(email);
        }
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        Response response = RestAssured.given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(body)
                .post("/auth/login");

        String token = response.jsonPath().getString("data.token");
        if (token == null) {
            throw new RuntimeException("Login failed for: " + email
                    + " | Status: " + response.statusCode()
                    + " | Body: " + response.body().asString());
        }
        tokenCache.put(email, token);
        return token;
    }
}

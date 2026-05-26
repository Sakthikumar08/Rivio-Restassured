package com.rivio.api.tests;

import com.aventstack.extentreports.ExtentTest;
import com.rivio.api.base.BaseTest;
import com.rivio.api.utils.ExtentReportManager;
import com.rivio.api.utils.JsonDataReader;
import com.rivio.api.utils.TokenManager;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Module 1: Authentication & Users (5 endpoints)
 * Base URL: /auth/login | /users
 */
public class AuthTest extends BaseTest {

    private static int createdUserId;
    // Unique per run — prevents email-uniqueness conflict on re-runs
    private static final String NEW_USER_EMAIL =
            "api.test." + System.currentTimeMillis() + "@rivio.com";

    @Test(priority = 1)
    public void TC001_loginWithSuperAdmin() {
        ExtentTest test = ExtentReportManager.createTest("TC001_loginWithSuperAdmin",
                "POST /auth/login — Verify Super Admin login returns JWT token");
        try {
            String body = JsonDataReader.getAsString("testdata/auth_data.json", "superAdmin");
            Response response = getSpec().body(body).post("/auth/login");

            Assert.assertEquals(response.statusCode(), 200, "Expected 200 OK");
            Assert.assertTrue(response.jsonPath().getBoolean("success"), "success flag should be true");
            Assert.assertNotNull(response.jsonPath().getString("data.token"), "Token must not be null");
            Assert.assertEquals(response.jsonPath().getString("data.role"), "Super Admin");

            test.pass("Super Admin login successful. Role: " + response.jsonPath().getString("data.role"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_loginWithHR() {
        ExtentTest test = ExtentReportManager.createTest("TC002_loginWithHR",
                "POST /auth/login — Verify HR login returns JWT token");
        try {
            String body = JsonDataReader.getAsString("testdata/auth_data.json", "hr");
            Response response = getSpec().body(body).post("/auth/login");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getString("data.token"));

            test.pass("HR login successful. Status: " + response.statusCode());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3)
    public void TC003_loginWithManager() {
        ExtentTest test = ExtentReportManager.createTest("TC003_loginWithManager",
                "POST /auth/login — Verify Manager login returns JWT token");
        try {
            String body = JsonDataReader.getAsString("testdata/auth_data.json", "manager");
            Response response = getSpec().body(body).post("/auth/login");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getString("data.token"));

            test.pass("Manager login successful. Status: " + response.statusCode());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4)
    public void TC004_loginWithPayrollManager() {
        ExtentTest test = ExtentReportManager.createTest("TC004_loginWithPayrollManager",
                "POST /auth/login — Verify Payroll Manager login returns JWT token");
        try {
            String body = JsonDataReader.getAsString("testdata/auth_data.json", "payroll");
            Response response = getSpec().body(body).post("/auth/login");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getString("data.token"));

            test.pass("Payroll Manager login successful. Status: " + response.statusCode());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 5)
    public void TC005_loginWithEmployee() {
        ExtentTest test = ExtentReportManager.createTest("TC005_loginWithEmployee",
                "POST /auth/login — Verify Employee login returns JWT token");
        try {
            String body = JsonDataReader.getAsString("testdata/auth_data.json", "employee");
            Response response = getSpec().body(body).post("/auth/login");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getString("data.token"));

            test.pass("Employee login successful. Status: " + response.statusCode());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 6)
    public void TC006_createUser() {
        ExtentTest test = ExtentReportManager.createTest("TC006_createUser",
                "POST /users — Create a new user with Employee role");
        try {
            String body = "{\"email\":\"" + NEW_USER_EMAIL + "\",\"password\":\"Test@12345\",\"roleId\":5}";
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/users");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdUserId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdUserId > 0, "Created user ID should be a positive number");

            test.pass("User created successfully. ID: " + createdUserId
                    + " | Email: " + response.jsonPath().getString("data.email"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 7)
    public void TC007_getAllUsersPaginated() {
        ExtentTest test = ExtentReportManager.createTest("TC007_getAllUsersPaginated",
                "GET /users — Fetch all users with pagination");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .get("/users");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().get("data.content"), "content list must not be null");

            int total = response.jsonPath().getInt("data.totalElements");
            test.pass("Users fetched. Total elements: " + total);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 8, dependsOnMethods = "TC006_createUser")
    public void TC008_resetUserPassword() {
        ExtentTest test = ExtentReportManager.createTest("TC008_resetUserPassword",
                "POST /users/{id}/reset-password — Reset password for created user");
        try {
            String body = JsonDataReader.getAsString("testdata/auth_data.json", "resetPassword");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .post("/users/" + createdUserId + "/reset-password");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Password reset successful for userId: " + createdUserId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 9, dependsOnMethods = "TC006_createUser")
    public void TC009_deleteUser() {
        ExtentTest test = ExtentReportManager.createTest("TC009_deleteUser",
                "DELETE /users/{id} — Delete the user created in TC006");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/users/" + createdUserId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("User deleted successfully. ID: " + createdUserId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

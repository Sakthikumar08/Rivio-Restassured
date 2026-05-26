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
 * Module 2: Roles & Permissions (7 endpoints)
 */
public class RolesPermissionsTest extends BaseTest {

    private static int createdRoleId;
    // Unique per run — Role.name has a unique DB constraint, no DELETE endpoint exists
    private static final long   TS               = System.currentTimeMillis();
    private static final String ROLE_NAME         = "API Role " + TS;
    private static final String ROLE_NAME_UPDATED = "API Role Updated " + TS;

    @Test(priority = 1)
    public void TC001_getAllPermissions() {
        ExtentTest test = ExtentReportManager.createTest("TC001_getAllPermissions",
                "GET /permissions — Fetch all system permissions");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/permissions");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"), "Permissions list must not be null");

            int count = response.jsonPath().getList("data").size();
            test.pass("Permissions fetched. Count: " + count);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_getAllRoles() {
        ExtentTest test = ExtentReportManager.createTest("TC002_getAllRoles",
                "GET /roles — Fetch all roles");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/roles");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            int count = response.jsonPath().getList("data").size();
            test.pass("Roles fetched. Count: " + count);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3)
    public void TC003_getRoleById() {
        ExtentTest test = ExtentReportManager.createTest("TC003_getRoleById",
                "GET /roles/{id} — Fetch Super Admin role by ID 1");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/roles/1");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getInt("data.id"), 1);
            Assert.assertEquals(response.jsonPath().getString("data.name"), "Super Admin");

            test.pass("Role fetched. Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4)
    public void TC004_createRole() {
        ExtentTest test = ExtentReportManager.createTest("TC004_createRole",
                "POST /roles — Create a new role");
        try {
            String body = "{\"name\":\"" + ROLE_NAME + "\"}";
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/roles");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdRoleId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdRoleId > 0);

            test.pass("Role created. ID: " + createdRoleId
                    + " | Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 5, dependsOnMethods = "TC004_createRole")
    public void TC005_updateRole() {
        ExtentTest test = ExtentReportManager.createTest("TC005_updateRole",
                "PUT /roles/{id} — Update the role created in TC004");
        try {
            String body = "{\"name\":\"" + ROLE_NAME_UPDATED + "\"}";
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .put("/roles/" + createdRoleId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getString("data.name"), ROLE_NAME_UPDATED);

            test.pass("Role updated. New name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 6, dependsOnMethods = "TC004_createRole")
    public void TC006_getPermissionsForRole() {
        ExtentTest test = ExtentReportManager.createTest("TC006_getPermissionsForRole",
                "GET /roles/{id}/permissions — Fetch permissions for Super Admin role");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/roles/1/permissions");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            int count = response.jsonPath().getList("data").size();
            test.pass("Permissions for role ID 1 fetched. Count: " + count);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 7, dependsOnMethods = "TC004_createRole")
    public void TC007_bindPermissionsToRole() {
        ExtentTest test = ExtentReportManager.createTest("TC007_bindPermissionsToRole",
                "POST /roles/{id}/permissions — Bind permissions to the created role");
        try {
            String body = JsonDataReader.getAsString("testdata/roles_data.json", "bindPermissions");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .post("/roles/" + createdRoleId + "/permissions");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Permissions bound to role ID: " + createdRoleId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

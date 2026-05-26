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
 * Module 3: Company Structure — Locations, Departments, Designations (12 endpoints)
 */
public class CompanyStructureTest extends BaseTest {

    private static int createdLocationId;
    private static int createdDepartmentId;
    private static int createdDesignationId;

    // ─── LOCATIONS ───────────────────────────────────────────────────────────

    @Test(priority = 1)
    public void TC001_getAllLocations() {
        ExtentTest test = ExtentReportManager.createTest("TC001_getAllLocations",
                "GET /locations — Fetch all locations");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/locations");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            test.pass("Locations fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_createLocation() {
        ExtentTest test = ExtentReportManager.createTest("TC002_createLocation",
                "POST /locations — Create a new location");
        try {
            String body = JsonDataReader.getAsString("testdata/company_data.json", "createLocation");
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/locations");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdLocationId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdLocationId > 0);

            test.pass("Location created. ID: " + createdLocationId
                    + " | Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3, dependsOnMethods = "TC002_createLocation")
    public void TC003_updateLocation() {
        ExtentTest test = ExtentReportManager.createTest("TC003_updateLocation",
                "PUT /locations/{id} — Update the created location");
        try {
            String body = JsonDataReader.getAsString("testdata/company_data.json", "updateLocation");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).put("/locations/" + createdLocationId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getString("data.name"), "Mumbai Hub");

            test.pass("Location updated. New name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4, dependsOnMethods = "TC002_createLocation")
    public void TC004_deleteLocation() {
        ExtentTest test = ExtentReportManager.createTest("TC004_deleteLocation",
                "DELETE /locations/{id} — Delete the created location");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/locations/" + createdLocationId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Location deleted. ID: " + createdLocationId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── DEPARTMENTS ─────────────────────────────────────────────────────────

    @Test(priority = 5)
    public void TC005_getAllDepartments() {
        ExtentTest test = ExtentReportManager.createTest("TC005_getAllDepartments",
                "GET /departments — Fetch all departments");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/departments");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Departments fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 6)
    public void TC006_createDepartment() {
        ExtentTest test = ExtentReportManager.createTest("TC006_createDepartment",
                "POST /departments — Create a new department");
        try {
            String body = JsonDataReader.getAsString("testdata/company_data.json", "createDepartment");
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/departments");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdDepartmentId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdDepartmentId > 0);

            test.pass("Department created. ID: " + createdDepartmentId
                    + " | Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 7, dependsOnMethods = "TC006_createDepartment")
    public void TC007_updateDepartment() {
        ExtentTest test = ExtentReportManager.createTest("TC007_updateDepartment",
                "PUT /departments/{id} — Update the created department");
        try {
            String body = JsonDataReader.getAsString("testdata/company_data.json", "updateDepartment");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).put("/departments/" + createdDepartmentId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getString("data.name"), "API Dept Updated");

            test.pass("Department updated. New name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 8, dependsOnMethods = "TC006_createDepartment")
    public void TC008_deleteDepartment() {
        ExtentTest test = ExtentReportManager.createTest("TC008_deleteDepartment",
                "DELETE /departments/{id} — Delete the created department");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/departments/" + createdDepartmentId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Department deleted. ID: " + createdDepartmentId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── DESIGNATIONS ────────────────────────────────────────────────────────

    @Test(priority = 9)
    public void TC009_getAllDesignations() {
        ExtentTest test = ExtentReportManager.createTest("TC009_getAllDesignations",
                "GET /designations — Fetch all designations");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/designations");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Designations fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 10)
    public void TC010_createDesignation() {
        ExtentTest test = ExtentReportManager.createTest("TC010_createDesignation",
                "POST /designations — Create a new designation");
        try {
            String body = JsonDataReader.getAsString("testdata/company_data.json", "createDesignation");
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/designations");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdDesignationId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdDesignationId > 0);

            test.pass("Designation created. ID: " + createdDesignationId
                    + " | Title: " + response.jsonPath().getString("data.title"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 11, dependsOnMethods = "TC010_createDesignation")
    public void TC011_updateDesignation() {
        ExtentTest test = ExtentReportManager.createTest("TC011_updateDesignation",
                "PUT /designations/{id} — Update the created designation");
        try {
            String body = JsonDataReader.getAsString("testdata/company_data.json", "updateDesignation");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).put("/designations/" + createdDesignationId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getString("data.title"), "Senior API Engineer");

            test.pass("Designation updated. New title: " + response.jsonPath().getString("data.title"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 12, dependsOnMethods = "TC010_createDesignation")
    public void TC012_deleteDesignation() {
        ExtentTest test = ExtentReportManager.createTest("TC012_deleteDesignation",
                "DELETE /designations/{id} — Delete the created designation");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/designations/" + createdDesignationId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Designation deleted. ID: " + createdDesignationId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

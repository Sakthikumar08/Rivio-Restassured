package com.rivio.api.tests;

import com.aventstack.extentreports.ExtentTest;
import com.rivio.api.base.BaseTest;
import com.rivio.api.utils.ExtentReportManager;
import com.rivio.api.utils.JsonDataReader;
import com.rivio.api.utils.TokenManager;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Module 4: Employee Management (7 endpoints)
 * Uses seeded employee IDs 1–5; creates a fresh employee for write tests.
 */
public class EmployeeManagementTest extends BaseTest {

    private static int newUserId;
    private static int newEmployeeId;

    @BeforeClass
    public void createUserForOnboarding() {
        // Unique email per run — User.email has a unique DB constraint
        String email = "onboard.emp." + System.currentTimeMillis() + "@rivio.com";
        String body  = "{\"email\":\"" + email + "\",\"password\":\"Test@12345\",\"roleId\":5}";
        Response res = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/users");
        if (res.statusCode() == 201) {
            newUserId = res.jsonPath().getInt("data.id");
        }
    }

    @Test(priority = 1)
    public void TC001_onboardEmployee() {
        ExtentTest test = ExtentReportManager.createTest("TC001_onboardEmployee",
                "POST /employees — Onboard a new employee");
        try {
            Assert.assertTrue(newUserId > 0, "Pre-requisite: user creation must succeed before this test");

            String body = "{"
                    + "\"userId\":" + newUserId + ","
                    + "\"employeeCode\":\"EMP_API_001\","
                    + "\"firstName\":\"API\","
                    + "\"lastName\":\"Tester\","
                    + "\"departmentId\":1,"
                    + "\"designationId\":1,"
                    + "\"locationId\":1,"
                    + "\"reportsToProfileId\":null,"
                    + "\"joiningDate\":\"2026-05-26\","
                    + "\"employmentType\":\"FULL_TIME\""
                    + "}";

            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/employees");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            newEmployeeId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(newEmployeeId > 0);

            test.pass("Employee onboarded. Employee ID: " + newEmployeeId
                    + " | Name: " + response.jsonPath().getString("data.firstName"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_getEmployeeProfile() {
        ExtentTest test = ExtentReportManager.createTest("TC002_getEmployeeProfile",
                "GET /employees/{id} — Fetch employee profile by ID");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/employees/1");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getString("data.firstName"));
            Assert.assertNotNull(response.jsonPath().getString("data.employeeCode"));

            test.pass("Employee profile fetched. Name: "
                    + response.jsonPath().getString("data.firstName") + " "
                    + response.jsonPath().getString("data.lastName"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3)
    public void TC003_getEmployeeDirectory() {
        ExtentTest test = ExtentReportManager.createTest("TC003_getEmployeeDirectory",
                "GET /employees — Fetch employee directory (paginated)");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .get("/employees");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().get("data.content"));

            int total = response.jsonPath().getInt("data.totalElements");
            test.pass("Employee directory fetched. Total employees: " + total);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4)
    public void TC004_getEmployeesEligibleForAttendance() {
        ExtentTest test = ExtentReportManager.createTest("TC004_getEmployeesEligibleForAttendance",
                "GET /employees/eligible-for-attendance — Fetch employees eligible for attendance today");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .queryParam("date", "2026-05-27")
                    .get("/employees/eligible-for-attendance");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Eligible employees fetched. Count: "
                    + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 5, dependsOnMethods = "TC001_onboardEmployee")
    public void TC005_updateEmployeeJobDetails() {
        ExtentTest test = ExtentReportManager.createTest("TC005_updateEmployeeJobDetails",
                "PUT /employees/{id}/job-details — Update job details (promotion/transfer)");
        try {
            String body = JsonDataReader.getAsString("testdata/employee_data.json", "updateJobDetails");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .header("X-User-Id", "1")
                    .body(body)
                    .put("/employees/" + newEmployeeId + "/job-details");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Job details updated for employee ID: " + newEmployeeId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 6, dependsOnMethods = "TC001_onboardEmployee")
    public void TC006_updateEmployeeBasicInfo() {
        ExtentTest test = ExtentReportManager.createTest("TC006_updateEmployeeBasicInfo",
                "PATCH /employees/{id}/basic-info — Update phone and bank account");
        try {
            String body = JsonDataReader.getAsString("testdata/employee_data.json", "updateBasicInfo");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .patch("/employees/" + newEmployeeId + "/basic-info");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Basic info updated for employee ID: " + newEmployeeId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 7, dependsOnMethods = "TC001_onboardEmployee")
    public void TC007_updateEmployeeStatus() {
        ExtentTest test = ExtentReportManager.createTest("TC007_updateEmployeeStatus",
                "PUT /employees/{id}/status — Set employee status to NOTICE_PERIOD");
        try {
            String body = JsonDataReader.getAsString("testdata/employee_data.json", "updateStatus");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .put("/employees/" + newEmployeeId + "/status");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Status updated for employee ID: " + newEmployeeId + " → NOTICE_PERIOD");
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

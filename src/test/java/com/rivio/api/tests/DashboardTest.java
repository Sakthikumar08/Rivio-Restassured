package com.rivio.api.tests;

import com.aventstack.extentreports.ExtentTest;
import com.rivio.api.base.BaseTest;
import com.rivio.api.utils.ExtentReportManager;
import com.rivio.api.utils.TokenManager;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Module 9: Dashboard Analytics (2 endpoints)
 */
public class DashboardTest extends BaseTest {

    @Test(priority = 1)
    public void TC001_getAdminSummary() {
        ExtentTest test = ExtentReportManager.createTest("TC001_getAdminSummary",
                "GET /dashboard/admin-summary — Fetch admin KPIs");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/dashboard/admin-summary");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().get("data.totalEmployees"),
                    "totalEmployees must be present");
            Assert.assertNotNull(response.jsonPath().get("data.presentToday"),
                    "presentToday must be present");
            Assert.assertNotNull(response.jsonPath().get("data.pendingLeaveRequests"),
                    "pendingLeaveRequests must be present");
            Assert.assertNotNull(response.jsonPath().get("data.activePayCycles"),
                    "activePayCycles must be present");

            test.pass("Admin summary fetched."
                    + " Total Employees: "    + response.jsonPath().getLong("data.totalEmployees")
                    + " | Present Today: "    + response.jsonPath().getLong("data.presentToday")
                    + " | Pending Leaves: "   + response.jsonPath().getLong("data.pendingLeaveRequests")
                    + " | Active Pay Cycles: "+ response.jsonPath().getLong("data.activePayCycles"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_healthCheck() {
        ExtentTest test = ExtentReportManager.createTest("TC002_healthCheck",
                "GET /health — Verify the application health status");
        try {
            Response response = getSpec().get("/health");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Health check passed. Message: "
                    + response.jsonPath().getString("message"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

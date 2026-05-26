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
 * Module 5: Leave Management — Types, Balances, Requests (10 endpoints)
 */
public class LeaveManagementTest extends BaseTest {

    private static int createdLeaveTypeId;
    private static int createdLeaveRequestId;
    private static final int TEST_EMPLOYEE_ID = 5;  // seeded employee
    // Unique per run — LeaveType.name has a unique DB constraint
    private static final long   TS                  = System.currentTimeMillis();
    private static final String LEAVE_NAME          = "Test Leave " + TS;
    private static final String LEAVE_NAME_UPDATED  = "Test Leave Updated " + TS;

    // ─── LEAVE TYPES ─────────────────────────────────────────────────────────

    @Test(priority = 1)
    public void TC001_getAllLeaveTypes() {
        ExtentTest test = ExtentReportManager.createTest("TC001_getAllLeaveTypes",
                "GET /leave-types — Fetch all leave types");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/leave-types");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            test.pass("Leave types fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_createLeaveType() {
        ExtentTest test = ExtentReportManager.createTest("TC002_createLeaveType",
                "POST /leave-types — Create a new leave type");
        try {
            String body = "{\"name\":\"" + LEAVE_NAME + "\",\"yearlyAllotment\":5.0,\"carryForwardLimit\":0.0}";
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/leave-types");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdLeaveTypeId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdLeaveTypeId > 0);

            test.pass("Leave type created. ID: " + createdLeaveTypeId
                    + " | Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3, dependsOnMethods = "TC002_createLeaveType")
    public void TC003_updateLeaveType() {
        ExtentTest test = ExtentReportManager.createTest("TC003_updateLeaveType",
                "PUT /leave-types/{id} — Update the created leave type");
        try {
            String body = "{\"name\":\"" + LEAVE_NAME_UPDATED + "\",\"yearlyAllotment\":7.0,\"carryForwardLimit\":0.0}";
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).put("/leave-types/" + createdLeaveTypeId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getString("data.name"), LEAVE_NAME_UPDATED);

            test.pass("Leave type updated. Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4, dependsOnMethods = "TC002_createLeaveType")
    public void TC004_deleteLeaveType() {
        ExtentTest test = ExtentReportManager.createTest("TC004_deleteLeaveType",
                "DELETE /leave-types/{id} — Delete the created leave type");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/leave-types/" + createdLeaveTypeId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Leave type deleted. ID: " + createdLeaveTypeId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── LEAVE BALANCES ──────────────────────────────────────────────────────

    @Test(priority = 5)
    public void TC005_allocateLeaveBalances() {
        ExtentTest test = ExtentReportManager.createTest("TC005_allocateLeaveBalances",
                "POST /leave-balances/allocate — Batch allocate leave balances for 2026");
        try {
            String body = JsonDataReader.getAsString("testdata/leave_data.json", "allocateBalances");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).post("/leave-balances/allocate");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Leave balances allocated for year 2026. Message: "
                    + response.jsonPath().getString("message"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 6)
    public void TC006_getEmployeeLeaveBalances() {
        ExtentTest test = ExtentReportManager.createTest("TC006_getEmployeeLeaveBalances",
                "GET /employees/{id}/leave-balances — Fetch leave balances for employee 5");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .queryParam("year", 2026)
                    .get("/employees/" + TEST_EMPLOYEE_ID + "/leave-balances");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            test.pass("Leave balances fetched. Count: "
                    + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── LEAVE REQUESTS ──────────────────────────────────────────────────────

    @Test(priority = 7)
    public void TC007_getLeaveRequestHistory() {
        ExtentTest test = ExtentReportManager.createTest("TC007_getLeaveRequestHistory",
                "GET /employees/{id}/leave-requests — Fetch leave history for employee 5");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/employees/" + TEST_EMPLOYEE_ID + "/leave-requests");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Leave requests fetched. Count: "
                    + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 8)
    public void TC008_applyForLeave() {
        ExtentTest test = ExtentReportManager.createTest("TC008_applyForLeave",
                "POST /leave-requests — Apply for casual leave for employee 5");
        try {
            String body = JsonDataReader.getAsString("testdata/leave_data.json", "applyLeave");
            Response response = getAuthSpec(TokenManager.getEmployeeToken())
                    .body(body).post("/leave-requests");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdLeaveRequestId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdLeaveRequestId > 0);

            test.pass("Leave request created. ID: " + createdLeaveRequestId
                    + " | Status: " + response.jsonPath().getString("data.status"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 9, dependsOnMethods = "TC008_applyForLeave")
    public void TC009_approveLeaveRequest() {
        ExtentTest test = ExtentReportManager.createTest("TC009_approveLeaveRequest",
                "PUT /leave-status-updates/{id} — Approve the leave request");
        try {
            String body = JsonDataReader.getAsString("testdata/leave_data.json", "approveLeave");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .header("X-Manager-Id", "1")
                    .body(body)
                    .put("/leave-status-updates/" + createdLeaveRequestId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Leave request approved. ID: " + createdLeaveRequestId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 10)
    public void TC010_withdrawLeaveRequest() {
        ExtentTest test = ExtentReportManager.createTest("TC010_withdrawLeaveRequest",
                "DELETE /leave-requests/{id} — Apply and immediately withdraw a leave request");
        try {
            // Apply a new leave request to withdraw
            String applyBody = "{"
                    + "\"employeeProfileId\":5,"
                    + "\"leaveTypeId\":1,"
                    + "\"startDate\":\"2026-06-23\","
                    + "\"endDate\":\"2026-06-23\","
                    + "\"daysRequested\":1.0"
                    + "}";
            Response applyResponse = getAuthSpec(TokenManager.getEmployeeToken())
                    .body(applyBody).post("/leave-requests");
            Assert.assertEquals(applyResponse.statusCode(), 200);

            int withdrawId = applyResponse.jsonPath().getInt("data.id");

            Response deleteResponse = getAuthSpec(TokenManager.getEmployeeToken())
                    .delete("/leave-requests/" + withdrawId);

            Assert.assertEquals(deleteResponse.statusCode(), 200);
            Assert.assertTrue(deleteResponse.jsonPath().getBoolean("success"));

            test.pass("Leave request withdrawn successfully. ID: " + withdrawId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

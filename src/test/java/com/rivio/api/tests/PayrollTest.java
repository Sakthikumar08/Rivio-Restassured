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
 * Module 8: Payroll Management — Salary Components, Pay Cycles, Payslips (10 endpoints)
 */
public class PayrollTest extends BaseTest {

    private static int createdSalaryComponentId;
    private static int createdPayCycleId;
    private static final int TEST_EMPLOYEE_ID = 1;   // seeded employee with salary components
    private static final int EXISTING_PAY_CYCLE_ID = 1; // seeded January 2026 cycle

    // ─── SALARY COMPONENTS ───────────────────────────────────────────────────

    @Test(priority = 1)
    public void TC001_getSalaryComponentsForEmployee() {
        ExtentTest test = ExtentReportManager.createTest("TC001_getSalaryComponentsForEmployee",
                "GET /salary-components/employee/{id} — Fetch salary components for employee 1");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/salary-components/employee/" + TEST_EMPLOYEE_ID);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertFalse(response.jsonPath().getList("data").isEmpty(),
                    "Employee should have salary components from seed data");

            test.pass("Salary components fetched. Count: "
                    + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_createSalaryComponent() {
        ExtentTest test = ExtentReportManager.createTest("TC002_createSalaryComponent",
                "POST /salary-components/employee/{id} — Add transport allowance for employee 1");
        try {
            String body = JsonDataReader.getAsString("testdata/payroll_data.json", "createSalaryComponent");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .post("/salary-components/employee/" + TEST_EMPLOYEE_ID);

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdSalaryComponentId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdSalaryComponentId > 0);

            test.pass("Salary component created. ID: " + createdSalaryComponentId
                    + " | Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3, dependsOnMethods = "TC002_createSalaryComponent")
    public void TC003_updateSalaryComponent() {
        ExtentTest test = ExtentReportManager.createTest("TC003_updateSalaryComponent",
                "PUT /salary-components/{id} — Update transport allowance value");
        try {
            String body = JsonDataReader.getAsString("testdata/payroll_data.json", "updateSalaryComponent");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .put("/salary-components/" + createdSalaryComponentId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getDouble("data.value"), 6000.00, 0.01);

            test.pass("Salary component updated. New value: "
                    + response.jsonPath().getDouble("data.value"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4, dependsOnMethods = "TC002_createSalaryComponent")
    public void TC004_deleteSalaryComponent() {
        ExtentTest test = ExtentReportManager.createTest("TC004_deleteSalaryComponent",
                "DELETE /salary-components/{id} — Remove the created salary component");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/salary-components/" + createdSalaryComponentId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Salary component deleted. ID: " + createdSalaryComponentId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── PAY CYCLES ──────────────────────────────────────────────────────────

    @Test(priority = 5)
    public void TC005_createPayCycle() {
        ExtentTest test = ExtentReportManager.createTest("TC005_createPayCycle",
                "POST /pay-cycles — Create June 2026 pay cycle");
        try {
            String body = JsonDataReader.getAsString("testdata/payroll_data.json", "createPayCycle");
            Response response = getAuthSpec(TokenManager.getPayrollToken()).body(body).post("/pay-cycles");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdPayCycleId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdPayCycleId > 0);

            test.pass("Pay cycle created. ID: " + createdPayCycleId
                    + " | Name: " + response.jsonPath().getString("data.cycleName"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 6)
    public void TC006_getAllPayCycles() {
        ExtentTest test = ExtentReportManager.createTest("TC006_getAllPayCycles",
                "GET /pay-cycles — Fetch all pay cycles");
        try {
            Response response = getAuthSpec(TokenManager.getPayrollToken()).get("/pay-cycles");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            test.pass("Pay cycles fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 7, dependsOnMethods = "TC005_createPayCycle")
    public void TC007_generatePayslips() {
        ExtentTest test = ExtentReportManager.createTest("TC007_generatePayslips",
                "POST /pay-cycles/{id}/generate-payslips — Generate payslips for June 2026");
        try {
            Response response = getAuthSpec(TokenManager.getPayrollToken())
                    .post("/pay-cycles/" + createdPayCycleId + "/generate-payslips");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Payslips generated for pay cycle ID: " + createdPayCycleId
                    + " | Message: " + response.jsonPath().getString("message"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 8, dependsOnMethods = "TC007_generatePayslips")
    public void TC008_finalizePayCycle() {
        ExtentTest test = ExtentReportManager.createTest("TC008_finalizePayCycle",
                "PUT /pay-cycles/{id}/status — Finalize the June 2026 pay cycle");
        try {
            String body = JsonDataReader.getAsString("testdata/payroll_data.json", "finalizePayCycle");
            Response response = getAuthSpec(TokenManager.getPayrollToken())
                    .body(body)
                    .put("/pay-cycles/" + createdPayCycleId + "/status");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Pay cycle finalized. ID: " + createdPayCycleId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── PAYSLIPS ────────────────────────────────────────────────────────────

    @Test(priority = 9, dependsOnMethods = "TC007_generatePayslips")
    public void TC009_getAllPayslipsForCycle() {
        ExtentTest test = ExtentReportManager.createTest("TC009_getAllPayslipsForCycle",
                "GET /pay-cycles/{id}/payslips — Fetch all payslips for June 2026");
        try {
            Response response = getAuthSpec(TokenManager.getPayrollToken())
                    .get("/pay-cycles/" + createdPayCycleId + "/payslips");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Payslips fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 10, dependsOnMethods = "TC007_generatePayslips")
    public void TC010_getPayslipForEmployee() {
        ExtentTest test = ExtentReportManager.createTest("TC010_getPayslipForEmployee",
                "GET /pay-cycles/{id}/payslips/employee/{empId} — Fetch payslip for employee 1");
        try {
            Response response = getAuthSpec(TokenManager.getPayrollToken())
                    .get("/pay-cycles/" + createdPayCycleId + "/payslips/employee/" + TEST_EMPLOYEE_ID);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().get("data.netPay"),
                    "netPay must be present in the payslip");

            test.pass("Payslip fetched. Net Pay: "
                    + response.jsonPath().getDouble("data.netPay"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

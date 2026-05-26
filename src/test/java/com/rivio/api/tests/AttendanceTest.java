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
 * Module 6: Attendance & Scheduling — Attendance, Bulk Upload, Work Days, Holidays (11 endpoints)
 */
public class AttendanceTest extends BaseTest {

    private static long createdAttendanceId;
    private static int createdHolidayId;

    // ─── ATTENDANCE ──────────────────────────────────────────────────────────

    @Test(priority = 1)
    public void TC001_getOrgAttendanceForDay() {
        ExtentTest test = ExtentReportManager.createTest("TC001_getOrgAttendanceForDay",
                "GET /attendance?date= — Fetch org-wide attendance for a specific date");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .queryParam("date", "2026-04-01")
                    .get("/attendance");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Org attendance fetched for 2026-04-01. Count: "
                    + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_getEmployeeAttendanceHistory() {
        ExtentTest test = ExtentReportManager.createTest("TC002_getEmployeeAttendanceHistory",
                "GET /attendance/employee/{id}/history — Fetch attendance history for employee 5");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .queryParam("startDate", "2026-01-01")
                    .queryParam("endDate",   "2026-04-28")
                    .get("/attendance/employee/5/history");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Employee attendance history fetched. Count: "
                    + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3)
    public void TC003_manualPunchIn() {
        ExtentTest test = ExtentReportManager.createTest("TC003_manualPunchIn",
                "POST /attendance — Manual punch-in for employee 5 on 2026-05-29");
        try {
            String body = JsonDataReader.getAsString("testdata/attendance_data.json", "punchIn");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .header("X-User-Id", "1")
                    .body(body)
                    .post("/attendance");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdAttendanceId = response.jsonPath().getLong("data.id");
            Assert.assertTrue(createdAttendanceId > 0);

            test.pass("Punch-in recorded. Attendance ID: " + createdAttendanceId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4, dependsOnMethods = "TC003_manualPunchIn")
    public void TC004_manualPunchOut() {
        ExtentTest test = ExtentReportManager.createTest("TC004_manualPunchOut",
                "PATCH /attendance/{id}/punch-out — Manual punch-out for the attendance record");
        try {
            String body = JsonDataReader.getAsString("testdata/attendance_data.json", "punchOut");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .patch("/attendance/" + createdAttendanceId + "/punch-out");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Punch-out recorded for attendance ID: " + createdAttendanceId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── BULK UPLOAD ─────────────────────────────────────────────────────────

    @Test(priority = 5)
    public void TC005_downloadAttendanceCsvTemplate() {
        ExtentTest test = ExtentReportManager.createTest("TC005_downloadAttendanceCsvTemplate",
                "GET /attendance/upload/template — Download the CSV template");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/attendance/upload/template");

            Assert.assertEquals(response.statusCode(), 200);
            String contentType = response.contentType();
            Assert.assertTrue(
                    contentType.contains("csv") || contentType.contains("octet-stream")
                            || contentType.contains("text"),
                    "Content type should be CSV or octet-stream, got: " + contentType);

            test.pass("CSV template downloaded. Content-Type: " + contentType);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 6)
    public void TC006_uploadAttendanceCsv() {
        ExtentTest test = ExtentReportManager.createTest("TC006_uploadAttendanceCsv",
                "POST /attendance/upload — Upload attendance CSV file");
        try {
            // Simple CSV with seeded employee code
            String csv = "Employee Code,Date,Punch In,Punch Out\n"
                       + "EMP001,2026-05-30,09:00:00,18:00:00\n"
                       + "EMP002,2026-05-30,09:00:00,18:00:00";

            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .contentType("multipart/form-data")
                    .multiPart("file", "attendance.csv", csv.getBytes(), "text/csv")
                    .post("/attendance/upload");

            Assert.assertEquals(response.statusCode(), 200);

            test.pass("CSV upload response received. Status: " + response.statusCode()
                    + " | Message: " + response.jsonPath().getString("message"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── WORK DAYS ───────────────────────────────────────────────────────────

    @Test(priority = 7)
    public void TC007_getAllWorkDays() {
        ExtentTest test = ExtentReportManager.createTest("TC007_getAllWorkDays",
                "GET /work-days — Fetch all work day configurations");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/work-days");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            test.pass("Work days fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 8)
    public void TC008_updateWorkDay() {
        ExtentTest test = ExtentReportManager.createTest("TC008_updateWorkDay",
                "PUT /work-days/{id} — Toggle Saturday as non-working (ID=6)");
        try {
            // Saturday has id=6 in seed data; toggle it, then restore
            String body = JsonDataReader.getAsString("testdata/attendance_data.json", "updateWorkDay");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).put("/work-days/6");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Work day updated. ID: 6 (Saturday)");
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── HOLIDAYS ────────────────────────────────────────────────────────────

    @Test(priority = 9)
    public void TC009_getAllHolidays() {
        ExtentTest test = ExtentReportManager.createTest("TC009_getAllHolidays",
                "GET /holidays — Fetch all holidays");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/holidays");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            test.pass("Holidays fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 10)
    public void TC010_createHoliday() {
        ExtentTest test = ExtentReportManager.createTest("TC010_createHoliday",
                "POST /holidays — Create Christmas holiday");
        try {
            String body = JsonDataReader.getAsString("testdata/attendance_data.json", "createHoliday");
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/holidays");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            createdHolidayId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(createdHolidayId > 0);

            test.pass("Holiday created. ID: " + createdHolidayId
                    + " | Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 11, dependsOnMethods = "TC010_createHoliday")
    public void TC011_deleteHoliday() {
        ExtentTest test = ExtentReportManager.createTest("TC011_deleteHoliday",
                "DELETE /holidays/{id} — Delete the created holiday");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/holidays/" + createdHolidayId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Holiday deleted. ID: " + createdHolidayId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

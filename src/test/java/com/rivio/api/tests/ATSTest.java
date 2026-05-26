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
 * Module 7: Applicant Tracking System — Job Openings & Candidates (10 endpoints)
 */
public class ATSTest extends BaseTest {

    private static int mainOpeningId;    // used for candidate tests
    private static int deleteOpeningId;  // used for delete test
    private static int candidateId;

    @BeforeClass
    public void createMainJobOpening() {
        // Create the primary job opening used by all candidate tests
        String body = "{\"title\":\"Backend Developer - Test\",\"departmentId\":3,\"locationId\":1}";
        Response res = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/job-openings");
        if (res.statusCode() == 201) {
            mainOpeningId = res.jsonPath().getInt("data.id");
        }
    }

    // ─── JOB OPENINGS ────────────────────────────────────────────────────────

    @Test(priority = 1)
    public void TC001_createJobOpening() {
        ExtentTest test = ExtentReportManager.createTest("TC001_createJobOpening",
                "POST /job-openings — Create a new job opening (to be closed & deleted)");
        try {
            String body = JsonDataReader.getAsString("testdata/ats_data.json", "createJobOpeningDel");
            Response response = getAuthSpec(TokenManager.getAdminToken()).body(body).post("/job-openings");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            deleteOpeningId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(deleteOpeningId > 0);

            test.pass("Job opening created. ID: " + deleteOpeningId
                    + " | Title: " + response.jsonPath().getString("data.title"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void TC002_getAllJobOpenings() {
        ExtentTest test = ExtentReportManager.createTest("TC002_getAllJobOpenings",
                "GET /job-openings — Fetch all job openings");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken()).get("/job-openings");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertNotNull(response.jsonPath().getList("data"));

            test.pass("Job openings fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3)
    public void TC003_getJobOpeningById() {
        ExtentTest test = ExtentReportManager.createTest("TC003_getJobOpeningById",
                "GET /job-openings/{id} — Fetch the main job opening by ID");
        try {
            Assert.assertTrue(mainOpeningId > 0,
                    "Pre-requisite: mainOpeningId must be set from @BeforeClass");

            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/job-openings/" + mainOpeningId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getInt("data.id"), mainOpeningId);

            test.pass("Job opening fetched. Title: " + response.jsonPath().getString("data.title"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 4, dependsOnMethods = "TC001_createJobOpening")
    public void TC004_updateJobOpeningStatus() {
        ExtentTest test = ExtentReportManager.createTest("TC004_updateJobOpeningStatus",
                "PATCH /job-openings/{id}/status — Close the delete-target opening");
        try {
            String body = JsonDataReader.getAsString("testdata/ats_data.json", "updateJobStatus");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).patch("/job-openings/" + deleteOpeningId + "/status");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Job opening status updated to CLOSED. ID: " + deleteOpeningId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 5, dependsOnMethods = "TC001_createJobOpening")
    public void TC005_deleteJobOpening() {
        ExtentTest test = ExtentReportManager.createTest("TC005_deleteJobOpening",
                "DELETE /job-openings/{id} — Delete the temporary job opening");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .delete("/job-openings/" + deleteOpeningId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Job opening deleted. ID: " + deleteOpeningId);
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    // ─── CANDIDATES ──────────────────────────────────────────────────────────

    @Test(priority = 6)
    public void TC006_applyCandidate() {
        ExtentTest test = ExtentReportManager.createTest("TC006_applyCandidate",
                "POST /job-openings/{id}/candidates — Apply a candidate to the main opening");
        try {
            Assert.assertTrue(mainOpeningId > 0,
                    "Pre-requisite: mainOpeningId must be set from @BeforeClass");

            String body = JsonDataReader.getAsString("testdata/ats_data.json", "applyCandidate");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body)
                    .post("/job-openings/" + mainOpeningId + "/candidates");

            Assert.assertEquals(response.statusCode(), 201);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            candidateId = response.jsonPath().getInt("data.id");
            Assert.assertTrue(candidateId > 0);

            test.pass("Candidate applied. ID: " + candidateId
                    + " | Name: " + response.jsonPath().getString("data.name"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 7, dependsOnMethods = "TC006_applyCandidate")
    public void TC007_getCandidatesForOpening() {
        ExtentTest test = ExtentReportManager.createTest("TC007_getCandidatesForOpening",
                "GET /job-openings/{id}/candidates — List candidates for the main opening");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/job-openings/" + mainOpeningId + "/candidates");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertFalse(response.jsonPath().getList("data").isEmpty(),
                    "Candidate list should not be empty");

            test.pass("Candidates fetched. Count: " + response.jsonPath().getList("data").size());
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 8, dependsOnMethods = "TC006_applyCandidate")
    public void TC008_getCandidateById() {
        ExtentTest test = ExtentReportManager.createTest("TC008_getCandidateById",
                "GET /candidates/{id} — Fetch candidate by ID");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .get("/candidates/" + candidateId);

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));
            Assert.assertEquals(response.jsonPath().getInt("data.id"), candidateId);
            Assert.assertEquals(response.jsonPath().getString("data.stage"), "APPLIED");

            test.pass("Candidate fetched. Name: " + response.jsonPath().getString("data.name")
                    + " | Stage: " + response.jsonPath().getString("data.stage"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 9, dependsOnMethods = "TC006_applyCandidate")
    public void TC009_updateCandidateStage() {
        ExtentTest test = ExtentReportManager.createTest("TC009_updateCandidateStage",
                "PUT /candidates/{id}/stage — Move candidate to INTERVIEWING stage");
        try {
            String body = JsonDataReader.getAsString("testdata/ats_data.json", "updateStageInterviewing");
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .body(body).put("/candidates/" + candidateId + "/stage");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Candidate stage updated. ID: " + candidateId + " → INTERVIEWING");
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 10, dependsOnMethods = "TC009_updateCandidateStage")
    public void TC010_hireCandidate() {
        ExtentTest test = ExtentReportManager.createTest("TC010_hireCandidate",
                "POST /candidates/{id}/hire — Convert candidate to employee");
        try {
            Response response = getAuthSpec(TokenManager.getAdminToken())
                    .post("/candidates/" + candidateId + "/hire");

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getBoolean("success"));

            test.pass("Candidate hired successfully. ID: " + candidateId
                    + " | Message: " + response.jsonPath().getString("message"));
        } catch (AssertionError e) {
            test.fail("Assertion failed: " + e.getMessage());
            throw e;
        }
    }
}

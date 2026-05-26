package com.rivio.api.base;

import com.rivio.api.utils.ExtentReportManager;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

public class BaseTest {

    protected static final String BASE_URL =
            "https://riviobackendspringboot-production-a9df.up.railway.app/api";

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {
        RestAssured.baseURI = BASE_URL;
        ExtentReportManager.getInstance();
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        ExtentReportManager.flush();
    }

    protected static RequestSpecification getAuthSpec(String token) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token);
    }

    protected static RequestSpecification getSpec() {
        return RestAssured.given()
                .contentType(ContentType.JSON);
    }
}

package com.portfolio.automation.tests.base;

import com.portfolio.automation.config.FrameworkConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

import static io.restassured.http.ContentType.JSON;

public abstract class ApiBaseTest {
    protected RequestSpecification requestSpecification;

    @BeforeClass(alwaysRun = true)
    public void configureApiClient() {
        requestSpecification = new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.apiBaseUrl())
                .setContentType(JSON)
                .setAccept(JSON)
                .build();
    }
}

package edu.cbu.swe.nook.acceptance;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Black-box acceptance tests over HTTP with REST Assured.
 * By default they start the application on a random port (in the normal build).
 * With -Dnook.baseUrl=... (Maven profile "acceptance") they run against a deployed environment instead;
 * the embedded server is still started but not used.
 * Tests use a day a few days ahead of the real clock and clean up what they create,
 * so they can run repeatedly against the same environment.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class AcceptanceTestBase {

    static final String PASSWORD = "nook-demo";

    @LocalServerPort
    int localPort;

    String baseUrl;

    @BeforeEach
    void target() {
        String external = System.getProperty("nook.baseUrl");
        baseUrl = external != null && !external.isBlank() ? external : "http://localhost:" + localPort;
    }

    RequestSpecification as(String user) {
        return RestAssured.given().baseUri(baseUrl).auth().preemptive().basic(user, PASSWORD)
                .contentType("application/json").accept("application/json");
    }

    RequestSpecification anonymous() {
        return RestAssured.given().baseUri(baseUrl);
    }

    /** A test day inside the 14-day booking horizon, offset per test class to avoid clashes between classes. */
    static LocalDate testDay(int offset) {
        return LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(2 + offset);
    }
}

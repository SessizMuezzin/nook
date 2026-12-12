package edu.cbu.swe.nook.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * NFR-01 (performance). Workload: 200 bookings stored (5 days x 8 rooms x 5 two-hour bookings),
 * then 100 consecutive GET /api/availability requests for one of those days by a signed-in student,
 * after 10 warm-up requests. Threshold: the 95th percentile response time is below 1000 ms.
 * Environment: wherever the test runs (embedded H2 in the build, PostgreSQL in the deployed CI
 * test environment); the measured values are written to target/nfr/ for the evidence index.
 */
class PerformanceNfrAcceptanceIT extends AcceptanceTestBase {

    static final int DAYS = 5;
    static final String[] ROOMS = {"A-1", "A-2", "A-3", "B-1", "B-2", "B-3", "LAB-1", "LAB-2"};
    static final String[][] SLOTS = {{"08:00", "10:00"}, {"10:00", "12:00"}, {"12:00", "14:00"}, {"14:00", "16:00"}, {"16:00", "18:00"}};
    static final int REQUESTS = 100;
    static final long P95_LIMIT_MS = 1000;

    @Test
    void availabilityP95IsBelowOneSecondWith200Bookings() throws IOException {
        List<Integer> created = new ArrayList<>();
        try {
            for (int d = 0; d < DAYS; d++) {
                LocalDate day = testDay(5 + d);
                for (String room : ROOMS) {
                    for (String[] s : SLOTS) {
                        created.add(as("desk").body("""
                                        {"roomCode":"%s","start":"%sT%s","end":"%sT%s"}""".formatted(room, day, s[0], day, s[1]))
                                .post("/api/reservations").then().statusCode(201).extract().path("id"));
                    }
                }
            }
            assertThat(created).hasSize(200);

            LocalDate measured = testDay(5);
            for (int i = 0; i < 10; i++) {
                as("ayse").get("/api/availability?date={d}", measured).then().statusCode(200);
            }
            List<Long> millis = new ArrayList<>();
            for (int i = 0; i < REQUESTS; i++) {
                long t0 = System.nanoTime();
                as("ayse").get("/api/availability?date={d}", measured).then().statusCode(200);
                millis.add((System.nanoTime() - t0) / 1_000_000);
            }
            Collections.sort(millis);
            long p50 = millis.get(REQUESTS / 2 - 1);
            long p95 = millis.get((int) Math.ceil(REQUESTS * 0.95) - 1);
            long max = millis.getLast();
            write(p50, p95, max);
            assertThat(p95).as("p95 response time in ms").isLessThan(P95_LIMIT_MS);
        } finally {
            for (Integer id : created) {
                as("desk").post("/api/reservations/{id}/cancel", id);
            }
        }
    }

    private void write(long p50, long p95, long max) throws IOException {
        Path dir = Path.of("target", "nfr");
        Files.createDirectories(dir);
        String env = System.getProperty("nook.baseUrl") == null ? "embedded-h2" : "deployed";
        String json = """
                {"nfr":"NFR-01","environment":"%s","baseUrl":"%s","measuredAt":"%s","bookings":200,"requests":%d,
                 "p50Ms":%d,"p95Ms":%d,"maxMs":%d,"limitP95Ms":%d,"passed":%s}
                """.formatted(env, baseUrl, Instant.now(), REQUESTS, p50, p95, max, P95_LIMIT_MS, p95 < P95_LIMIT_MS);
        Files.writeString(dir.resolve("performance-" + env + ".json"), json);
        System.out.println("NFR-01 " + json);
    }
}

package edu.cbu.swe.nook.acceptance;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * AS-3 (desk workflow): the desk blocks a room for cleaning, students cannot book it and cannot use
 * desk functions, the desk sees the block in the day view and removes it. Traces to UR-05, UR-06, SR-13..SR-15.
 */
class DeskAcceptanceIT extends AcceptanceTestBase {

    @Test
    void deskBlocksARoomForCleaningAndStudentsAreKeptOut() {
        LocalDate day = testDay(2);
        int block = as("desk").body("""
                        {"roomCode":"B-1","start":"%sT08:00","end":"%sT12:00","reason":"Deep cleaning"}""".formatted(day, day))
                .post("/api/admin/blocks").then().statusCode(201).extract().path("id");
        try {
            as("zeynep").body("""
                            {"roomCode":"B-1","start":"%sT09:00","end":"%sT10:00"}""".formatted(day, day))
                    .post("/api/reservations").then().statusCode(409).body("code", equalTo("ROOM_NOT_AVAILABLE"));
            as("zeynep").get("/api/admin/day?date={d}", day).then().statusCode(403);
            as("desk").get("/api/admin/day?date={d}", day).then().statusCode(200).body("blocks.reason", hasItem("Deep cleaning"));
        } finally {
            as("desk").delete("/api/admin/blocks/{id}", block).then().statusCode(204);
        }
    }

    @Test
    void anonymousVisitorsCannotReachTheApi() {
        anonymous().get("/api/availability?date={d}", testDay(2)).then().statusCode(401);
        anonymous().get("/actuator/health").then().statusCode(200).body("status", equalTo("UP"));
    }
}

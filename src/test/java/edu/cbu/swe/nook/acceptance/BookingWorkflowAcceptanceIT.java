package edu.cbu.swe.nook.acceptance;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * AS-1 (main workflow): see a free slot -> book it -> it is taken for everyone -> cancel -> free again.
 * Traces to UR-01..UR-03, SR-01..SR-03, SR-10, SR-11.
 */
class BookingWorkflowAcceptanceIT extends AcceptanceTestBase {

    @Test
    void studentBooksSeesAndCancelsAStudyRoom() {
        LocalDate day = testDay(0);
        String start = day + "T10:00:00";

        // Given room A-3 is free at 10:00 on the test day
        as("ayse").get("/api/availability?date={d}", day).then().statusCode(200)
                .body("find { it.roomCode == 'A-3' }.slots.find { it.start == '%s' }.state".formatted(start), equalTo("FREE"));

        // When Ayşe books A-3 10:00-11:30
        int id = as("ayse").body("""
                        {"roomCode":"A-3","start":"%sT10:00","end":"%sT11:30"}""".formatted(day, day))
                .post("/api/reservations").then().statusCode(201)
                .body("status", equalTo("ACTIVE")).extract().path("id");
        try {
            // Then the slot shows as BOOKED for another student and the booking is in Ayşe's list
            as("mert").get("/api/availability?date={d}", day).then()
                    .body("find { it.roomCode == 'A-3' }.slots.find { it.start == '%s' }.state".formatted(start), equalTo("BOOKED"));
            as("ayse").get("/api/reservations/mine").then().body("id", hasItem(id));
        } finally {
            // When she cancels, the reservation is CANCELLED and the slot is FREE again
            as("ayse").post("/api/reservations/{id}/cancel", id).then().statusCode(200).body("status", equalTo("CANCELLED"));
        }
        as("mert").get("/api/availability?date={d}", day).then()
                .body("find { it.roomCode == 'A-3' }.slots.find { it.start == '%s' }.state".formatted(start), equalTo("FREE"));
    }
}

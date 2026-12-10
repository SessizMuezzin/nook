package edu.cbu.swe.nook.acceptance;

import static org.hamcrest.Matchers.equalTo;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * AS-2 (proposal rule, course example): Given Room B-2 is booked 14:00-15:00 by Ayşe,
 * when Mert asks for 14:30-15:30 the request is refused and Ayşe's booking is untouched;
 * when Mert asks for 15:00-16:00 the booking is accepted. Traces to SR-03, NFR-02.
 */
class ConflictAcceptanceIT extends AcceptanceTestBase {

    @Test
    void overlappingRequestIsRefusedAndAdjacentRequestIsAccepted() {
        LocalDate day = testDay(1);
        int ayse = as("ayse").body(json("B-2", day, "14:00", "15:00")).post("/api/reservations")
                .then().statusCode(201).extract().path("id");
        Integer mert = null;
        try {
            as("mert").body(json("B-2", day, "14:30", "15:30")).post("/api/reservations")
                    .then().statusCode(409).body("code", equalTo("ROOM_NOT_AVAILABLE"));
            as("ayse").get("/api/reservations/mine").then()
                    .body("find { it.id == %d }.status".formatted(ayse), equalTo("ACTIVE"))
                    .body("find { it.id == %d }.end".formatted(ayse), equalTo(day + "T15:00:00"));

            mert = as("mert").body(json("B-2", day, "15:00", "16:00")).post("/api/reservations")
                    .then().statusCode(201).extract().path("id");
        } finally {
            as("desk").body("{\"reason\":\"test clean-up\"}").post("/api/reservations/{id}/cancel", ayse);
            if (mert != null) {
                as("desk").body("{\"reason\":\"test clean-up\"}").post("/api/reservations/{id}/cancel", mert);
            }
        }
    }

    static String json(String room, LocalDate day, String from, String to) {
        return """
                {"roomCode":"%s","start":"%sT%s","end":"%sT%s"}""".formatted(room, day, from, day, to);
    }
}

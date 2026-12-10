package edu.cbu.swe.nook.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.domain.Reservation;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** Integration tests: HTTP API + security + service + JPA + H2 (SR-01, SR-03..SR-08, SR-10). */
class ReservationApiIT extends IntegrationTestBase {

    static final String PASSWORD = "nook-demo";

    ResultActions book(String user, String room, String from, String to) throws Exception {
        String body = """
                {"roomCode":"%s","start":"2026-12-15T%s","end":"2026-12-15T%s"}""".formatted(room, from, to);
        return mvc.perform(post("/api/reservations").with(httpBasic(user, PASSWORD))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void studentBooksAFreeRoom() throws Exception {
        book("ayse", "B-2", "14:00", "15:00")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.roomCode").value("B-2"))
                .andExpect(jsonPath("$.owner").value("ayse"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        assertThat(reservations.count()).isEqualTo(1);
    }

    @Test
    void overlappingRequestIsRefusedAndExistingBookingIsUntouched() throws Exception {
        book("ayse", "B-2", "14:00", "15:00").andExpect(status().isCreated());
        Reservation before = reservations.findAll().getFirst();

        book("mert", "B-2", "14:30", "15:30")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_NOT_AVAILABLE"));

        assertThat(reservations.count()).isEqualTo(1);
        Reservation after = reservations.findAll().getFirst();
        assertThat(after.getStartTime()).isEqualTo(before.getStartTime());
        assertThat(after.getEndTime()).isEqualTo(before.getEndTime());
        assertThat(after.getStatus()).isEqualTo(before.getStatus());
    }

    @Test
    void adjacentRequestIsAccepted() throws Exception {
        book("ayse", "B-2", "14:00", "15:00").andExpect(status().isCreated());
        book("mert", "B-2", "15:00", "16:00").andExpect(status().isCreated());
        assertThat(reservations.count()).isEqualTo(2);
    }

    @Test
    void sameIntervalInAnotherRoomIsAccepted() throws Exception {
        book("ayse", "B-2", "14:00", "15:00").andExpect(status().isCreated());
        book("mert", "B-3", "14:00", "15:00").andExpect(status().isCreated());
    }

    @Test
    void ruleViolationReturns422WithCode() throws Exception {
        book("ayse", "B-2", "21:30", "22:30")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("OUTSIDE_OPENING_HOURS"));
        assertThat(reservations.count()).isZero();
    }

    @Test
    void unknownRoomReturns404() throws Exception {
        book("ayse", "Z-9", "14:00", "15:00").andExpect(status().isNotFound());
    }

    @Test
    void missingFieldReturns400() throws Exception {
        mvc.perform(post("/api/reservations").with(httpBasic("ayse", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"roomCode\":\"B-2\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anonymousRequestIsRejectedWith401() throws Exception {
        mvc.perform(get("/api/reservations/mine")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejectedWith401() throws Exception {
        mvc.perform(get("/api/reservations/mine").with(httpBasic("ayse", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    void myReservationsListsOnlyMyOwn() throws Exception {
        book("ayse", "B-2", "14:00", "15:00");
        book("mert", "B-3", "14:00", "15:00");
        mvc.perform(get("/api/reservations/mine").with(httpBasic("ayse", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].roomCode").value("B-2"));
    }
}

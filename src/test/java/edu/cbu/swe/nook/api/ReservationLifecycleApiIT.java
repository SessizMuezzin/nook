package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Cancel and end-now through the API, including persistence of the state change (SR-11, SR-12). */
class ReservationLifecycleApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void ownerCancelsAndTheSlotCanBeBookedAgain() throws Exception {
        long id = api.bookId("ayse", "B-2", "2026-12-15T14:00", "2026-12-15T15:00");
        api.cancel("ayse", id).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        api.book("mert", "B-2", "2026-12-15T14:00", "2026-12-15T15:00").andExpect(status().isCreated());
    }

    @Test
    void anotherStudentGets403AndTheBookingStaysActive() throws Exception {
        long id = api.bookId("ayse", "B-2", "2026-12-15T14:00", "2026-12-15T15:00");
        api.cancel("mert", id).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("NOT_ALLOWED"));
        api.get("ayse", "/api/reservations/mine").andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void deskStaffCancelsOnSomeonesBehalf() throws Exception {
        long id = api.bookId("ayse", "B-2", "2026-12-15T14:00", "2026-12-15T15:00");
        api.cancel("desk", id, "Room flooded").andExpect(status().isOk())
                .andExpect(jsonPath("$.closedBy").value("desk"))
                .andExpect(jsonPath("$.closedReason").value("Room flooded"));
    }

    @Test
    void deskStaffWithoutReasonGets422AndTheBookingStaysActive() throws Exception {
        long id = api.bookId("ayse", "B-2", "2026-12-15T14:00", "2026-12-15T15:00");
        api.cancel("desk", id).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("REASON_REQUIRED"));
        api.get("ayse", "/api/reservations/mine").andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void cancellingAfterTheStartReturns422() throws Exception {
        long id = api.bookId("zeynep", "A-1", "2026-12-15T14:00", "2026-12-15T16:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T15:10"));
        api.cancel("zeynep", id).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("ALREADY_STARTED"));
    }

    @Test
    void proposalScenarioEndNowFreesTheRestOfTheAfternoon() throws Exception {
        CLOCK.set(LocalDateTime.parse("2026-12-15T13:50"));
        long id = api.bookId("zeynep", "A-1", "2026-12-15T14:00", "2026-12-15T16:00");
        api.book("emre", "A-1", "2026-12-15T14:00", "2026-12-15T16:00").andExpect(status().isConflict());

        CLOCK.set(LocalDateTime.parse("2026-12-15T15:10"));
        api.endNow("zeynep", id).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENDED_EARLY"))
                .andExpect(jsonPath("$.end").value("2026-12-15T15:10:00"));

        api.book("emre", "A-1", "2026-12-15T15:30", "2026-12-15T16:00").andExpect(status().isCreated());
    }

    @Test
    void anotherStudentMayNotEndSomeonesBookingEither() throws Exception {
        // review of PR #7: end-now had no 403 test, only cancel had
        long id = api.bookId("zeynep", "A-1", "2026-12-15T14:00", "2026-12-15T16:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T15:10"));
        api.endNow("mert", id).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("NOT_ALLOWED"));
        api.get("zeynep", "/api/reservations/mine").andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void zeroLengthIntervalIsRefused() throws Exception {
        // review of PR #1: 10:00-10:00 must not be accepted (TimeSlot itself allows it; the policy refuses it)
        api.book("ayse", "B-2", "2026-12-15T10:00", "2026-12-15T10:00").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_INTERVAL"));
    }

    @Test
    void unknownReservationReturns404() throws Exception {
        api.cancel("ayse", 999_999).andExpect(status().isNotFound());
    }
}

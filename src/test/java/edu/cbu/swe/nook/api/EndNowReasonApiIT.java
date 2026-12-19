package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** SR-30 / CR-10: desk staff ending someone else's booking early must give a reason (1-200 characters). */
class EndNowReasonApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void staffEndingSomeoneElsesBookingWithoutReasonReturns422() throws Exception {
        long id = api.bookId("ayse", "A-1", "2026-12-15T10:00", "2026-12-15T12:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T11:00"));
        api.endNow("desk", id)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("REASON_REQUIRED"));
    }

    @Test
    void ownerCanEndOwnBookingWithoutReason() throws Exception {
        long id = api.bookId("ayse", "A-1", "2026-12-15T10:00", "2026-12-15T12:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T11:00"));
        api.endNow("ayse", id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENDED_EARLY"));
    }

    @Test
    void staffReasonOf200CharactersIsAcceptedAndStored() throws Exception {
        long id = api.bookId("ayse", "A-1", "2026-12-15T10:00", "2026-12-15T12:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T11:00"));
        String reason = "r".repeat(200);
        api.postJson("desk", "/api/reservations/" + id + "/end-now", "{\"reason\":\"" + reason + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENDED_EARLY"))
                .andExpect(jsonPath("$.closedReason").value(reason));
    }

    @Test
    void staffReasonOf201CharactersReturns422() throws Exception {
        long id = api.bookId("ayse", "A-1", "2026-12-15T10:00", "2026-12-15T12:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T11:00"));
        String reason = "r".repeat(201);
        api.postJson("desk", "/api/reservations/" + id + "/end-now", "{\"reason\":\"" + reason + "\"}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("REASON_REQUIRED"));
    }
}

package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * NOOK-23 / SR-25 (kit K-6): a student may have at most 2 pending lab requests that still hold a room.
 * Every request is one hour and they do not overlap, so neither the daily quota (240 min) nor SR-24 interferes.
 */
class PendingLimitApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void aThirdPendingLabRequestIsRefused() throws Exception {
        api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T11:00");
        api.bookId("emre", "LAB-2", "2026-12-16T12:00", "2026-12-16T13:00");
        api.book("emre", "LAB-1", "2026-12-16T14:00", "2026-12-16T15:00")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("TOO_MANY_PENDING"));
    }

    // Review of PR #27: the lower side of the limit, stated on its own instead of only through bookId above
    @Test
    void aSecondPendingRequestIsStillAllowed() throws Exception {
        api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T11:00");
        api.book("emre", "LAB-2", "2026-12-16T12:00", "2026-12-16T13:00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"));
    }

    @Test
    void aRejectedRequestNoLongerCounts() throws Exception {
        long first = api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T11:00");
        api.bookId("emre", "LAB-2", "2026-12-16T12:00", "2026-12-16T13:00");
        api.postJson("desk", "/api/admin/reservations/" + first + "/reject", "{\"reason\":\"Schedule conflict\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
        api.book("emre", "LAB-1", "2026-12-16T14:00", "2026-12-16T15:00").andExpect(status().isCreated());
    }

    @Test
    void studyRoomsAreNotLimited() throws Exception {
        api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T11:00");
        api.bookId("emre", "LAB-2", "2026-12-16T12:00", "2026-12-16T13:00");
        api.book("emre", "A-1", "2026-12-16T14:00", "2026-12-16T15:00").andExpect(status().isCreated());
    }

    @Test
    void aLapsedRequestNoLongerCounts() throws Exception {
        api.bookId("emre", "LAB-1", "2026-12-15T10:00", "2026-12-15T11:00");
        api.bookId("emre", "LAB-2", "2026-12-16T10:00", "2026-12-16T11:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T10:30"));   // the first request was never decided and has lapsed (SR-22)
        api.book("emre", "LAB-1", "2026-12-16T14:00", "2026-12-16T15:00").andExpect(status().isCreated());
    }
}

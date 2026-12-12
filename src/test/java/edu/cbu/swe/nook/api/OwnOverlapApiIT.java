package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * NOOK-20 / SR-24 (member kit M-4): a student cannot hold two overlapping bookings in different rooms.
 * Touching intervals are fine; other students and staff are not affected.
 */
class OwnOverlapApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void aysesBooking() throws Exception {
        api = new ApiClient(mvc);
        api.book("ayse", "A-1", "2026-12-16T10:00", "2026-12-16T11:00").andExpect(status().isCreated());
    }

    @Test
    void overlappingRequestInAnotherRoomIsRefused() throws Exception {
        api.book("ayse", "B-1", "2026-12-16T10:30", "2026-12-16T11:30")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("OVERLAPS_OWN_BOOKING"));
    }

    @Test
    void touchingRequestInAnotherRoomIsAccepted() throws Exception {
        api.book("ayse", "B-1", "2026-12-16T11:00", "2026-12-16T12:00").andExpect(status().isCreated());
    }

    @Test
    void anotherStudentIsNotAffected() throws Exception {
        api.book("mert", "B-1", "2026-12-16T10:30", "2026-12-16T11:30").andExpect(status().isCreated());
    }

    @Test
    void staffMayHoldOverlappingBookings() throws Exception {
        api.book("desk", "B-1", "2026-12-16T10:00", "2026-12-16T11:00").andExpect(status().isCreated());
        api.book("desk", "B-2", "2026-12-16T10:00", "2026-12-16T11:00").andExpect(status().isCreated());
    }
}

package edu.cbu.swe.nook.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** CR-02 through the API and the database (V3 migration columns). */
class LabApprovalApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void studentLabRequestIsPendingAndHoldsTheSlotUntilApproved() throws Exception {
        long id = api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T12:00");
        api.get("emre", "/api/reservations/mine").andExpect(jsonPath("$[0].status").value("PENDING_APPROVAL"));
        api.book("mert", "LAB-1", "2026-12-16T11:00", "2026-12-16T12:00").andExpect(status().isConflict());
        api.get("desk", "/api/admin/pending").andExpect(jsonPath("$[0].id").value(id));

        api.postJson("desk", "/api/admin/reservations/" + id + "/approve", "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.decidedBy").value("desk"));
        api.get("desk", "/api/admin/pending").andExpect(jsonPath("$.length()").value(0));
        assertThat(reservations.findById(id).orElseThrow().getDecidedAt()).isEqualTo(DEFAULT_NOW);
    }

    @Test
    void rejectedRequestFreesTheSlot() throws Exception {
        long id = api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T12:00");
        api.postJson("desk", "/api/admin/reservations/" + id + "/reject", "{\"reason\":\"Lab maintenance\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
        api.book("mert", "LAB-1", "2026-12-16T10:00", "2026-12-16T12:00").andExpect(status().isCreated());
    }

    @Test
    void rejectionReasonIsReturnedToTheStudent() throws Exception {
        // NOOK-24 / SR-29: the stored reason is part of the API answer, so the page can show it to the student
        long id = api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T12:00");
        api.postJson("desk", "/api/admin/reservations/" + id + "/reject", "{\"reason\":\"Lab reserved for an exam\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rejectionReason").value("Lab reserved for an exam"));
        api.get("emre", "/api/reservations/mine")
                .andExpect(jsonPath("$[0].rejectionReason").value("Lab reserved for an exam"));
    }

    @Test
    void studentsCannotApprove() throws Exception {
        long id = api.bookId("emre", "LAB-2", "2026-12-16T10:00", "2026-12-16T12:00");
        api.postJson("mert", "/api/admin/reservations/" + id + "/approve", "").andExpect(status().isForbidden());
        api.postJson("emre", "/api/admin/reservations/" + id + "/approve", "").andExpect(status().isForbidden());
    }

    @Test
    void lateApprovalIsRefusedAndPendingTimeCountsTowardsTheQuota() throws Exception {
        long id = api.bookId("emre", "LAB-2", "2026-12-15T10:00", "2026-12-15T13:00");
        api.book("emre", "A-1", "2026-12-15T14:00", "2026-12-15T15:30")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("QUOTA_EXCEEDED"));
        CLOCK.set(LocalDateTime.parse("2026-12-15T10:05"));
        api.postJson("desk", "/api/admin/reservations/" + id + "/approve", "")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("ALREADY_STARTED"));
    }

    @Test
    void studyRoomsAreStillConfirmedImmediately() throws Exception {
        api.book("emre", "A-1", "2026-12-16T10:00", "2026-12-16T12:00")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void undecidedRequestLapsesAtItsStartAndFreesTheLabAndTheQuota() throws Exception {
        // NOOK-21 / SR-22: review finding – nobody could release an undecided request after its start
        api.bookId("emre", "LAB-2", "2026-12-15T10:00", "2026-12-15T13:00");
        CLOCK.set(LocalDateTime.parse("2026-12-15T10:30"));
        api.book("mert", "LAB-2", "2026-12-15T11:00", "2026-12-15T12:00").andExpect(status().isCreated());
        api.book("emre", "A-1", "2026-12-15T14:00", "2026-12-15T17:00").andExpect(status().isCreated());
    }
    @Test
    void rejectWithoutReasonReturns422AndKeepsPendingApproval() throws Exception {
        long id = api.bookId("emre", "LAB-1", "2026-12-16T10:00", "2026-12-16T12:00");
        api.postJson("desk", "/api/admin/reservations/" + id + "/reject", "{}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("REASON_REQUIRED"));
        api.get("desk", "/api/admin/pending").andExpect(jsonPath("$[0].id").value(id));
    }
}

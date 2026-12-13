package edu.cbu.swe.nook.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReservationRejectTest {

    @Test
    void reject_withoutReason_failsWithReasonRequiredAndKeepsPending() {
        fail("NOOK-24 RED: gerekcesiz reddetmede 422 REASON_REQUIRED donmeli ve istek beklemede kalmalidir");
    }

    @Test
    void reject_withValidReason_marksRejectedAndSavesReason() {
        fail("NOOK-24 RED: gerekce ile reddedildiginde durum REJECTED olmali ve gerekce kaydedilmelidir");
    }
}

package edu.cbu.swe.nook.api;

import static org.assertj.core.api.Assertions.assertThat;

import edu.cbu.swe.nook.domain.BookingRuleViolation;
import edu.cbu.swe.nook.domain.ViolationCode;
import edu.cbu.swe.nook.service.ReservationService;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * NOOK-21 / SR-16 under concurrency (review finding): one student sends four 3-hour requests for four
 * different rooms at the same moment. The room lock does not serialise them, so the quota of 240 minutes
 * must be protected separately: exactly one request may succeed.
 */
class ConcurrentQuotaIT extends IntegrationTestBase {

    static final String[][] REQUESTS = {
            {"A-1", "08:00", "11:00"}, {"A-2", "11:00", "14:00"}, {"B-1", "14:00", "17:00"}, {"B-2", "17:00", "20:00"}};

    @Autowired
    ReservationService service;

    @RepeatedTest(5)
    void quotaHoldsWhenOneStudentBooksSeveralRoomsAtOnce() throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(REQUESTS.length);
        List<Future<String>> results = new ArrayList<>();
        try {
            for (String[] r : REQUESTS) {
                results.add(pool.submit(() -> {
                    go.await();
                    try {
                        service.book("ayse", r[0], LocalDateTime.parse("2026-12-16T" + r[1]),
                                LocalDateTime.parse("2026-12-16T" + r[2]));
                        return "CREATED";
                    } catch (BookingRuleViolation ex) {
                        return ex.code().name();
                    }
                }));
            }
            go.countDown();
            List<String> outcomes = new ArrayList<>();
            for (Future<String> f : results) {
                outcomes.add(f.get(30, TimeUnit.SECONDS));
            }
            assertThat(outcomes).filteredOn("CREATED"::equals).hasSize(1);
            assertThat(outcomes).filteredOn(o -> !o.equals("CREATED"))
                    .allMatch(ViolationCode.QUOTA_EXCEEDED.name()::equals);
        } finally {
            pool.shutdownNow();
        }
    }
}

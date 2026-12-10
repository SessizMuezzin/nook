package edu.cbu.swe.nook.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** A clock that tests can move. Replaces the production clock bean through @TestBean. */
public final class MutableClock extends Clock {

    public static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    private volatile Instant instant;

    public MutableClock(LocalDateTime now) {
        set(now);
    }

    public void set(LocalDateTime now) {
        this.instant = now.atZone(ZONE).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return ZONE;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException("fixed to " + ZONE);
    }

    @Override
    public Instant instant() {
        return instant;
    }
}

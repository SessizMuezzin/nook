package edu.cbu.swe.nook.domain;

import java.time.LocalTime;

/**
 * Configurable parameters of the booking rules. Values come from the client brief
 * (docs/requirements/client-brief.md) and can be changed through configuration.
 */
public record BookingRules(
        LocalTime opening,
        LocalTime closing,
        int minMinutes,
        int maxMinutes,
        int stepMinutes,
        int horizonDays,
        int dailyQuotaMinutes) {

    public static BookingRules defaults() {
        return new BookingRules(LocalTime.of(8, 0), LocalTime.of(22, 0), 30, 180, 30, 14, 240);
    }
}

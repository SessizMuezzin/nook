package edu.cbu.swe.nook.config;

import edu.cbu.swe.nook.domain.BookingRules;
import java.time.LocalTime;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Booking rule parameters, overridable with NOOK_RULES_* environment variables. Defaults follow the client brief. */
@ConfigurationProperties(prefix = "nook.rules")
public record RulesProperties(
        @DefaultValue("08:00") LocalTime opening,
        @DefaultValue("22:00") LocalTime closing,
        @DefaultValue("30") int minMinutes,
        @DefaultValue("180") int maxMinutes,
        @DefaultValue("30") int stepMinutes,
        @DefaultValue("14") int horizonDays,
        @DefaultValue("240") int dailyQuotaMinutes) {

    public BookingRules toRules() {
        return new BookingRules(opening, closing, minMinutes, maxMinutes, stepMinutes, horizonDays, dailyQuotaMinutes);
    }
}

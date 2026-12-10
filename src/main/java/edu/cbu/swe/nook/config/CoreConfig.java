package edu.cbu.swe.nook.config;

import edu.cbu.swe.nook.domain.BookingPolicy;
import edu.cbu.swe.nook.domain.BookingRules;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(RulesProperties.class)
public class CoreConfig {

    /** The single source of "now". Tests replace it with a controllable clock. */
    @Bean
    public Clock clock(@Value("${nook.zone}") ZoneId zone) {
        return Clock.system(zone);
    }

    @Bean
    public BookingRules bookingRules(RulesProperties properties) {
        return properties.toRules();
    }

    @Bean
    public BookingPolicy bookingPolicy(BookingRules rules) {
        return new BookingPolicy(rules);
    }
}

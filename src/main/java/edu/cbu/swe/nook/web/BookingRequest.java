package edu.cbu.swe.nook.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** {@code groupSize} is optional (NOOK-17); a missing value means one person. */
public record BookingRequest(@NotBlank String roomCode, @NotNull LocalDateTime start, @NotNull LocalDateTime end,
                             Integer groupSize) {

    public int groupSizeOrDefault() {
        return groupSize == null ? 1 : groupSize;
    }
}

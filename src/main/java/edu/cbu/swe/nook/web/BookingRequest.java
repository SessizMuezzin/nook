package edu.cbu.swe.nook.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingRequest(@NotBlank String roomCode, @NotNull LocalDateTime start, @NotNull LocalDateTime end) {
}

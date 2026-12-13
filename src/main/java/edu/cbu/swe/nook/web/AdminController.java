package edu.cbu.swe.nook.web;

import edu.cbu.swe.nook.domain.BookingRuleViolation;
import edu.cbu.swe.nook.domain.ViolationCode;
import edu.cbu.swe.nook.service.AdminService;
import edu.cbu.swe.nook.service.ReservationService;
import edu.cbu.swe.nook.service.ReservationView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Staff-only endpoints. Access is enforced in SecurityConfig ("/api/admin/**" requires role STAFF). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    public record BlockRequest(@NotBlank String roomCode, @NotNull LocalDateTime start, @NotNull LocalDateTime end,
                               @NotBlank @Size(max = 200) String reason) {
    }

    public record RejectRequest(String reason) {
    }

    private final AdminService service;
    private final ReservationService reservations;

    public AdminController(AdminService service, ReservationService reservations) {
        this.service = service;
        this.reservations = reservations;
    }

    @GetMapping("/pending")
    public List<ReservationView> pending() {
        return reservations.pendingApprovals();
    }

    @PostMapping("/reservations/{id}/approve")
    public ReservationView approve(@PathVariable Long id, Principal principal) {
        return reservations.approve(principal.getName(), id);
    }

    @PostMapping("/reservations/{id}/reject")
    public ReservationView reject(@PathVariable Long id,
                                  @RequestBody(required = false) RejectRequest request,
                                  Principal principal) {
        String reason = request != null ? request.reason() : null;
        return reservations.reject(principal.getName(), id, reason);
    }

    @ExceptionHandler(BookingRuleViolation.class)
    public ResponseEntity handleBookingRuleViolation(BookingRuleViolation ex) {        
        if (ex.code() == ViolationCode.REASON_REQUIRED) {
            return ResponseEntity.status(422)
                    .body(Map.of("code", "REASON_REQUIRED", "message", ex.getMessage()));
        }
        throw ex;
    }

    @GetMapping("/day")
    public AdminService.DayOverview day(@RequestParam LocalDate date) {
        return service.day(date);
    }

    @DeleteMapping("/blocks/{id}")
    public ResponseEntity<Void> unblock(@PathVariable Long id, Principal principal) {
        service.unblock(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/blocks")
    public ResponseEntity<AdminService.BlockView> block(@Valid @RequestBody BlockRequest request, Principal principal) {
        AdminService.BlockView created = service.block(principal.getName(), request.roomCode(), request.start(),
                request.end(), request.reason());
        return ResponseEntity.created(URI.create("/api/admin/blocks/" + created.id())).body(created);
    }
}

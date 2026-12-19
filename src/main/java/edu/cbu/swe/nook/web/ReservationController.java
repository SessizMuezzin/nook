package edu.cbu.swe.nook.web;

import edu.cbu.swe.nook.service.ReservationService;
import edu.cbu.swe.nook.service.ReservationView;
import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ReservationView> book(@Valid @RequestBody BookingRequest request, Principal principal) {
        ReservationView created = service.book(principal.getName(), request.roomCode(), request.start(), request.end(),
                request.groupSizeOrDefault());
        return ResponseEntity.created(URI.create("/api/reservations/" + created.id())).body(created);
    }

    @PostMapping("/{id}/cancel")
    public ReservationView cancel(@PathVariable Long id, @RequestBody(required = false) CancelRequest body,
                                  Principal principal) {
        return service.cancel(principal.getName(), id, body == null ? null : body.reason());
    }

    @PostMapping("/{id}/end-now")
    public ReservationView endNow(@PathVariable Long id, @RequestBody(required = false) CancelRequest body,
                                  Principal principal) {
        return service.endNow(principal.getName(), id, body == null ? null : body.reason());
    }

    @GetMapping("/mine")
    public List<ReservationView> mine(Principal principal) {
        return service.mine(principal.getName());
    }
}

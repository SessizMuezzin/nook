package edu.cbu.swe.nook.web;

import edu.cbu.swe.nook.service.AvailabilityService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AvailabilityController {

    private final AvailabilityService service;

    public AvailabilityController(AvailabilityService service) {
        this.service = service;
    }

    @GetMapping("/api/availability")
    public List<AvailabilityService.RoomDay> day(@RequestParam LocalDate date) {
        return service.day(date);
    }
}

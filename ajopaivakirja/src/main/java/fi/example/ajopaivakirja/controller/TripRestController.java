package fi.example.ajopaivakirja.controller;

import fi.example.ajopaivakirja.dto.TripForm;
import fi.example.ajopaivakirja.dto.TripStats;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Trip;
import fi.example.ajopaivakirja.service.AppUserService;
import fi.example.ajopaivakirja.service.StatsService;
import fi.example.ajopaivakirja.service.TripService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * RESTful-rajapinta (JSON). Vaatii kirjautumisen, esimerkiksi HTTP Basic:
 * curl -u kuski:salasana123 http://localhost:8080/api/trips
 */
@RestController
@RequestMapping("/api")
public class TripRestController {

    private final TripService tripService;
    private final AppUserService userService;
    private final StatsService statsService;

    public TripRestController(TripService tripService, AppUserService userService, StatsService statsService) {
        this.tripService = tripService;
        this.userService = userService;
        this.statsService = statsService;
    }

    @GetMapping("/trips")
    public List<Trip> list(Principal principal) {
        return tripService.findAll(currentUser(principal));
    }

    @GetMapping("/trips/{id}")
    public Trip get(@PathVariable Long id, Principal principal) {
        return tripService.findOne(id, currentUser(principal));
    }

    @PostMapping("/trips")
    @ResponseStatus(HttpStatus.CREATED)
    public Trip create(@Valid @RequestBody TripForm form, Principal principal) {
        return tripService.create(form, currentUser(principal));
    }

    @PutMapping("/trips/{id}")
    public Trip update(@PathVariable Long id, @Valid @RequestBody TripForm form, Principal principal) {
        return tripService.update(id, form, currentUser(principal));
    }

    @DeleteMapping("/trips/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) {
        tripService.delete(id, currentUser(principal));
    }

    @GetMapping("/stats")
    public TripStats stats(Principal principal) {
        return statsService.calculate(tripService.findAll(currentUser(principal)));
    }

    private AppUser currentUser(Principal principal) {
        return userService.getByUsername(principal.getName());
    }
}

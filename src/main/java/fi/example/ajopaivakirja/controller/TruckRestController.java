package fi.example.ajopaivakirja.controller;

import fi.example.ajopaivakirja.dto.TruckForm;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Truck;
import fi.example.ajopaivakirja.service.AppUserService;
import fi.example.ajopaivakirja.service.TruckService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/** RESTful-rajapinta autoille (JSON). Vaatii kirjautumisen kuten keikkarajapinta. */
@RestController
@RequestMapping("/api/trucks")
public class TruckRestController {

    private final TruckService truckService;
    private final AppUserService userService;

    public TruckRestController(TruckService truckService, AppUserService userService) {
        this.truckService = truckService;
        this.userService = userService;
    }

    @GetMapping
    public List<Truck> list(Principal principal) {
        return truckService.findAll(currentUser(principal));
    }

    @GetMapping("/{id}")
    public Truck get(@PathVariable Long id, Principal principal) {
        return truckService.findOne(id, currentUser(principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Truck create(@Valid @RequestBody TruckForm form, Principal principal) {
        return truckService.create(form, currentUser(principal));
    }

    @PutMapping("/{id}")
    public Truck update(@PathVariable Long id, @Valid @RequestBody TruckForm form, Principal principal) {
        return truckService.update(id, form, currentUser(principal));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) {
        truckService.delete(id, currentUser(principal));
    }

    private AppUser currentUser(Principal principal) {
        return userService.getByUsername(principal.getName());
    }
}

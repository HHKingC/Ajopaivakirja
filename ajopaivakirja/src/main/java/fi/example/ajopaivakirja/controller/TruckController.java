package fi.example.ajopaivakirja.controller;

import fi.example.ajopaivakirja.dto.TripStats;
import fi.example.ajopaivakirja.dto.TruckForm;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Trip;
import fi.example.ajopaivakirja.model.Truck;
import fi.example.ajopaivakirja.service.AppUserService;
import fi.example.ajopaivakirja.service.StatsService;
import fi.example.ajopaivakirja.service.TripService;
import fi.example.ajopaivakirja.service.TruckService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Selaimella käytettävät autosivut: lista, lisäys, muokkaus ja poisto. */
@Controller
@RequestMapping("/trucks")
public class TruckController {

    private final TruckService truckService;
    private final TripService tripService;
    private final AppUserService userService;
    private final StatsService statsService;

    public TruckController(TruckService truckService, TripService tripService,
                           AppUserService userService, StatsService statsService) {
        this.truckService = truckService;
        this.tripService = tripService;
        this.userService = userService;
        this.statsService = statsService;
    }

    /** Autokortit, joihin on laskettu kunkin auton omat tilastot. */
    @GetMapping
    public String list(Principal principal, Model model) {
        AppUser user = currentUser(principal);
        List<Truck> trucks = truckService.findAll(user);
        List<Trip> trips = tripService.findAll(user);

        // Lasketaan jokaiselle autolle tilastot sen omista keikoista
        Map<Long, TripStats> truckStats = new HashMap<>();
        for (Truck truck : trucks) {
            List<Trip> own = trips.stream()
                    .filter(t -> t.getTruck() != null && t.getTruck().getId().equals(truck.getId()))
                    .toList();
            truckStats.put(truck.getId(), statsService.calculate(own));
        }
        model.addAttribute("trucks", trucks);
        model.addAttribute("truckStats", truckStats);
        return "trucks";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("truckForm", new TruckForm());
        return prepareForm(model, "Uusi auto", "/trucks");
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("truckForm") TruckForm form, BindingResult result,
                         Principal principal, Model model) {
        if (result.hasErrors()) {
            return prepareForm(model, "Uusi auto", "/trucks");
        }
        truckService.create(form, currentUser(principal));
        return "redirect:/trucks";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        Truck truck = truckService.findOne(id, currentUser(principal));
        model.addAttribute("truckForm", TruckForm.fromTruck(truck));
        return prepareForm(model, "Muokkaa autoa", "/trucks/" + id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("truckForm") TruckForm form,
                         BindingResult result, Principal principal, Model model) {
        if (result.hasErrors()) {
            return prepareForm(model, "Muokkaa autoa", "/trucks/" + id);
        }
        truckService.update(id, form, currentUser(principal));
        return "redirect:/trucks";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal) {
        truckService.delete(id, currentUser(principal));
        return "redirect:/trucks";
    }

    private String prepareForm(Model model, String title, String action) {
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
        return "truck-form";
    }

    private AppUser currentUser(Principal principal) {
        return userService.getByUsername(principal.getName());
    }
}

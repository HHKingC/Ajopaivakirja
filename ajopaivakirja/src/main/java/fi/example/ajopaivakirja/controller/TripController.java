package fi.example.ajopaivakirja.controller;

import fi.example.ajopaivakirja.dto.TripForm;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Trip;
import fi.example.ajopaivakirja.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

/** Selaimella käytettävät keikkasivut: yleiskatsaus, lisäys, muokkaus, poisto ja CSV-vienti. */
@Controller
@RequestMapping("/trips")
public class TripController {

    private final TripService tripService;
    private final TruckService truckService;
    private final AppUserService userService;
    private final StatsService statsService;
    private final CsvExportService csvExportService;

    public TripController(TripService tripService, TruckService truckService, AppUserService userService,
                          StatsService statsService, CsvExportService csvExportService) {
        this.tripService = tripService;
        this.truckService = truckService;
        this.userService = userService;
        this.statsService = statsService;
        this.csvExportService = csvExportService;
    }

    /** Yleiskatsaus: yhteenveto, tulos-kaavio ja keikkalista. */
    @GetMapping
    public String list(Principal principal, Model model) {
        List<Trip> trips = tripService.findAll(currentUser(principal));
        model.addAttribute("trips", trips);
        model.addAttribute("stats", statsService.calculate(trips));
        model.addAttribute("bars", statsService.profitBars(trips, 12));
        return "trips";
    }

    /** Tyhjä lomake uuden keikan lisäämiseen. */
    @GetMapping("/new")
    public String newForm(Principal principal, Model model) {
        model.addAttribute("tripForm", new TripForm());
        return prepareForm(model, principal, "Uusi keikka", "/trips");
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("tripForm") TripForm form, BindingResult result,
                         Principal principal, Model model) {
        if (result.hasErrors()) {
            return prepareForm(model, principal, "Uusi keikka", "/trips");
        }
        tripService.create(form, currentUser(principal));
        return "redirect:/trips";
    }

    /** Muokkauslomake esitäytettynä. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        Trip trip = tripService.findOne(id, currentUser(principal));
        model.addAttribute("tripForm", TripForm.fromTrip(trip));
        return prepareForm(model, principal, "Muokkaa keikkaa", "/trips/" + id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("tripForm") TripForm form,
                         BindingResult result, Principal principal, Model model) {
        if (result.hasErrors()) {
            return prepareForm(model, principal, "Muokkaa keikkaa", "/trips/" + id);
        }
        tripService.update(id, form, currentUser(principal));
        return "redirect:/trips";
    }

    /** Poisto tehdään POST-pyynnöllä (ei GET), jotta CSRF-suoja kattaa sen. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal) {
        tripService.delete(id, currentUser(principal));
        return "redirect:/trips";
    }

    /** Lataa koko päiväkirjan CSV-tiedostona. */
    @GetMapping("/export.csv")
    public ResponseEntity<byte[]> exportCsv(Principal principal) {
        byte[] csv = csvExportService.toCsv(tripService.findAll(currentUser(principal)));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ajopaivakirja.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv);
    }

    /** Lisää lomakenäkymän yhteiset tiedot: otsikko, lähetysosoite ja käyttäjän autot valintalistaa varten. */
    private String prepareForm(Model model, Principal principal, String title, String action) {
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
        model.addAttribute("trucks", truckService.findAll(currentUser(principal)));
        return "trip-form";
    }

    /** Hakee kirjautuneen käyttäjän tietokannasta. */
    private AppUser currentUser(Principal principal) {
        return userService.getByUsername(principal.getName());
    }
}

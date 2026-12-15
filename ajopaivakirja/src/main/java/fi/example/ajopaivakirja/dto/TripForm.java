package fi.example.ajopaivakirja.dto;

import fi.example.ajopaivakirja.model.Trip;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Keikan lomaketiedot ja REST-rajapinnan pyyntörunko.
 * Käytetään erillistä luokkaa entiteetin sijaan, jotta käyttäjä ei voi
 * lomakkeella muuttaa esim. keikan omistajaa (mass assignment -haavoittuvuus).
 */
public class TripForm {

    @NotNull(message = "Päivämäärä puuttuu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tripDate = LocalDate.now();

    @NotBlank(message = "Lähtökaupunki puuttuu")
    @Size(max = 80)
    private String startCity;

    @NotBlank(message = "Kohdekaupunki puuttuu")
    @Size(max = 80)
    private String endCity;

    @Size(max = 80)
    private String cargo;

    /** Valitun auton id (valinnainen). Auto haetaan palvelussa, ja sen on kuuluttava käyttäjälle. */
    private Long truckId;

    @NotNull(message = "Matka puuttuu")
    @Min(value = 1, message = "Matkan on oltava vähintään 1 km")
    @Max(value = 20000, message = "Matka on liian pitkä")
    private Integer distanceKm;

    @NotNull(message = "Polttoaineen määrä puuttuu")
    @DecimalMin(value = "0.0", message = "Polttoaine ei voi olla negatiivinen")
    @DecimalMax(value = "10000.0", message = "Polttoaineen määrä on liian suuri")
    private Double fuelLiters;

    @NotNull(message = "Tulot puuttuvat")
    @Min(value = 0, message = "Tulot eivät voi olla negatiiviset")
    private Integer income;

    @NotNull(message = "Polttoainekulut puuttuvat")
    @Min(value = 0, message = "Kulut eivät voi olla negatiiviset")
    private Integer fuelCost;

    @Min(0)
    @Max(100)
    private Integer damagePercent = 0;

    @Size(max = 500, message = "Muistiinpano saa olla enintään 500 merkkiä")
    private String notes;

    /** Luo lomakkeen olemassa olevasta keikasta (muokkausnäkymää varten). */
    public static TripForm fromTrip(Trip trip) {
        TripForm form = new TripForm();
        form.tripDate = trip.getTripDate();
        form.startCity = trip.getStartCity();
        form.endCity = trip.getEndCity();
        form.cargo = trip.getCargo();
        form.truckId = trip.getTruckId();
        form.distanceKm = trip.getDistanceKm();
        form.fuelLiters = trip.getFuelLiters();
        form.income = trip.getIncome();
        form.fuelCost = trip.getFuelCost();
        form.damagePercent = trip.getDamagePercent();
        form.notes = trip.getNotes();
        return form;
    }

    /** Kopioi lomakkeen arvot keikkaan. Omistajaa ja autoa ei kosketa, ne asetetaan palvelussa. */
    public void applyTo(Trip trip) {
        trip.setTripDate(tripDate);
        trip.setStartCity(startCity.trim());
        trip.setEndCity(endCity.trim());
        trip.setCargo(cargo);
        trip.setDistanceKm(distanceKm);
        trip.setFuelLiters(fuelLiters);
        trip.setIncome(income);
        trip.setFuelCost(fuelCost);
        trip.setDamagePercent(damagePercent == null ? 0 : damagePercent);
        trip.setNotes(notes);
    }

    public LocalDate getTripDate() { return tripDate; }
    public void setTripDate(LocalDate tripDate) { this.tripDate = tripDate; }
    public String getStartCity() { return startCity; }
    public void setStartCity(String startCity) { this.startCity = startCity; }
    public String getEndCity() { return endCity; }
    public void setEndCity(String endCity) { this.endCity = endCity; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public Long getTruckId() { return truckId; }
    public void setTruckId(Long truckId) { this.truckId = truckId; }
    public Integer getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Integer distanceKm) { this.distanceKm = distanceKm; }
    public Double getFuelLiters() { return fuelLiters; }
    public void setFuelLiters(Double fuelLiters) { this.fuelLiters = fuelLiters; }
    public Integer getIncome() { return income; }
    public void setIncome(Integer income) { this.income = income; }
    public Integer getFuelCost() { return fuelCost; }
    public void setFuelCost(Integer fuelCost) { this.fuelCost = fuelCost; }
    public Integer getDamagePercent() { return damagePercent; }
    public void setDamagePercent(Integer damagePercent) { this.damagePercent = damagePercent; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

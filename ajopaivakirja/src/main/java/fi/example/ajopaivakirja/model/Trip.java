package fi.example.ajopaivakirja.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Yksi ajokeikka (rahtikuljetus) ajopäiväkirjassa.
 * Jokainen keikka kuuluu tasan yhdelle käyttäjälle.
 */
@Entity
@Table(name = "trip")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate tripDate;

    @Column(nullable = false)
    private String startCity;

    @Column(nullable = false)
    private String endCity;

    /** Rahdin nimi, esim. "Puutavara". */
    private String cargo;

    /**
     * Auto, jolla keikka ajettiin (valinnainen). JSON-vastauksessa näytetään vain
     * auton id ja nimi (getTruckId / getTruckName), ei koko oliota.
     */
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "truck_id")
    private Truck truck;

    /** Ajettu matka kilometreinä. */
    @Column(nullable = false)
    private Integer distanceKm;

    /** Kulutettu polttoaine litroina. */
    @Column(nullable = false)
    private Double fuelLiters;

    /** Keikasta saadut tulot euroina. */
    @Column(nullable = false)
    private Integer income;

    /** Polttoainekulut euroina. */
    @Column(nullable = false)
    private Integer fuelCost;

    /** Rahdin vauriot prosentteina (0-100). */
    private Integer damagePercent = 0;

    @Column(length = 500)
    private String notes;

    /**
     * Keikan omistaja. JsonIgnore estää käyttäjätietojen (ja salasanatiivisteen)
     * vuotamisen REST-rajapinnan JSON-vastaukseen.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    // ---------- Laskennalliset kentät (eivät tallennu kantaan) ----------

    /** Keskikulutus litroina sataa kilometriä kohti. */
    public double getConsumptionPer100Km() {
        if (distanceKm == null || distanceKm == 0 || fuelLiters == null) {
            return 0;
        }
        return Math.round(fuelLiters / distanceKm * 100 * 100) / 100.0;
    }

    /** Keikan tulos: tulot miinus polttoainekulut. */
    public int getProfit() {
        int tulot = income == null ? 0 : income;
        int kulut = fuelCost == null ? 0 : fuelCost;
        return tulot - kulut;
    }

    /** Auton id JSON-vastausta varten. */
    public Long getTruckId() {
        return truck == null ? null : truck.getId();
    }

    /** Auton nimi JSON-vastausta ja CSV-vientiä varten. */
    public String getTruckName() {
        return truck == null ? null : truck.getName();
    }

    // ---------- Getterit ja setterit ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getTripDate() { return tripDate; }
    public void setTripDate(LocalDate tripDate) { this.tripDate = tripDate; }
    public String getStartCity() { return startCity; }
    public void setStartCity(String startCity) { this.startCity = startCity; }
    public String getEndCity() { return endCity; }
    public void setEndCity(String endCity) { this.endCity = endCity; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public Truck getTruck() { return truck; }
    public void setTruck(Truck truck) { this.truck = truck; }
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
    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }
}

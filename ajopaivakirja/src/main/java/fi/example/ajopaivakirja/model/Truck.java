package fi.example.ajopaivakirja.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

/**
 * Käyttäjän oma kuorma-auto. Keikka voidaan liittää yhteen autoon,
 * jolloin autolle saadaan omat tilastot (kilometrit, kulutus, tuotto).
 */
@Entity
@Table(name = "truck")
public class Truck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Autolle itse annettu nimi, esim. "Pekka" tai "Punainen salama". */
    @Column(nullable = false, length = 60)
    private String name;

    private String brand;
    private String model;

    /** Rekisterinumero, esim. "ABC-123". */
    @Column(length = 12)
    private String licensePlate;

    private Integer horsepower;

    /** Polttoainesäiliön koko litroina. */
    private Integer fuelTankLiters;

    /** Mittarilukema, kun auto otettiin käyttöön. Keikkojen kilometrit lasketaan tämän päälle. */
    @Column(nullable = false)
    private Integer odometerKm = 0;

    /** Ostohinta euroina. */
    private Integer purchasePrice;

    /** Auton väri heksakoodina (#rrggbb). Käytetään kortin korostevärinä. */
    @Column(nullable = false, length = 7)
    private String color = "#0b5d6b";

    @Column(length = 500)
    private String notes;

    /** Auton omistaja. JsonIgnore estää käyttäjätietojen vuotamisen JSON-vastaukseen. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public Integer getHorsepower() { return horsepower; }
    public void setHorsepower(Integer horsepower) { this.horsepower = horsepower; }
    public Integer getFuelTankLiters() { return fuelTankLiters; }
    public void setFuelTankLiters(Integer fuelTankLiters) { this.fuelTankLiters = fuelTankLiters; }
    public Integer getOdometerKm() { return odometerKm; }
    public void setOdometerKm(Integer odometerKm) { this.odometerKm = odometerKm; }
    public Integer getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(Integer purchasePrice) { this.purchasePrice = purchasePrice; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }
}

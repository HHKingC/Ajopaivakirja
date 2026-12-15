package fi.example.ajopaivakirja.dto;

import fi.example.ajopaivakirja.model.Truck;
import jakarta.validation.constraints.*;

/** Auton lomaketiedot ja REST-rajapinnan pyyntörunko. */
public class TruckForm {

    @NotBlank(message = "Anna autolle nimi")
    @Size(max = 60)
    private String name;

    @Size(max = 60)
    private String brand;

    @Size(max = 60)
    private String model;

    @Size(max = 12, message = "Rekisterinumero saa olla enintään 12 merkkiä")
    private String licensePlate;

    @Min(0) @Max(5000)
    private Integer horsepower;

    @Min(0) @Max(10000)
    private Integer fuelTankLiters;

    @NotNull(message = "Mittarilukema puuttuu")
    @Min(value = 0, message = "Mittarilukema ei voi olla negatiivinen")
    private Integer odometerKm = 0;

    @Min(0)
    private Integer purchasePrice;

    /** Tarkka muoto estää satunnaisen sisällön päätymisen CSS-tyyliin. */
    @NotNull
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Värin muoto on #rrggbb")
    private String color = "#0b5d6b";

    @Size(max = 500, message = "Muistiinpano saa olla enintään 500 merkkiä")
    private String notes;

    /** Luo lomakkeen olemassa olevasta autosta (muokkausnäkymää varten). */
    public static TruckForm fromTruck(Truck truck) {
        TruckForm f = new TruckForm();
        f.name = truck.getName();
        f.brand = truck.getBrand();
        f.model = truck.getModel();
        f.licensePlate = truck.getLicensePlate();
        f.horsepower = truck.getHorsepower();
        f.fuelTankLiters = truck.getFuelTankLiters();
        f.odometerKm = truck.getOdometerKm();
        f.purchasePrice = truck.getPurchasePrice();
        f.color = truck.getColor();
        f.notes = truck.getNotes();
        return f;
    }

    /** Kopioi lomakkeen arvot autoon. Omistajaa ei kosketa. */
    public void applyTo(Truck truck) {
        truck.setName(name.trim());
        truck.setBrand(brand);
        truck.setModel(model);
        // Rekisterinumero tallennetaan aina isoilla kirjaimilla
        truck.setLicensePlate(licensePlate == null ? null : licensePlate.trim().toUpperCase());
        truck.setHorsepower(horsepower);
        truck.setFuelTankLiters(fuelTankLiters);
        truck.setOdometerKm(odometerKm);
        truck.setPurchasePrice(purchasePrice);
        truck.setColor(color);
        truck.setNotes(notes);
    }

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
}

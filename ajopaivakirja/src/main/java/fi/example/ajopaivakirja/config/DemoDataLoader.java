package fi.example.ajopaivakirja.config;

import fi.example.ajopaivakirja.dto.TripForm;
import fi.example.ajopaivakirja.dto.TruckForm;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Truck;
import fi.example.ajopaivakirja.service.AppUserService;
import fi.example.ajopaivakirja.service.TripService;
import fi.example.ajopaivakirja.service.TruckService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Lisää kehitysympäristöön (profiili "dev") demokäyttäjän, kaksi autoa ja esimerkkikeikkoja,
 * jotta sovellusta voi kokeilla heti. Tuotannossa tätä ei ajeta.
 * Tunnukset: kuski / salasana123
 */
@Component
@Profile("dev")
public class DemoDataLoader implements CommandLineRunner {

    private final AppUserService userService;
    private final TripService tripService;
    private final TruckService truckService;

    public DemoDataLoader(AppUserService userService, TripService tripService, TruckService truckService) {
        this.userService = userService;
        this.tripService = tripService;
        this.truckService = truckService;
    }

    @Override
    public void run(String... args) {
        if (userService.usernameTaken("kuski")) {
            return;
        }
        AppUser user = userService.register("kuski", "salasana123");

        Truck scania = addTruck(user, "Pekka", "Scania", "S 730", "ABC-123", 730, 900, 120000, 168000, "#0b5d6b");
        Truck volvo = addTruck(user, "Siniveli", "Volvo", "FH16", "XYZ-987", 750, 700, 45000, 152000, "#c2410c");

        addTrip(user, scania, "Berliini", "Varsova", "Autonosat", 575, 190.5, 4200, 310, 2);
        addTrip(user, volvo, "Calais", "Pariisi", "Elintarvikkeet", 290, 95.0, 2100, 150, 0);
        addTrip(user, scania, "Berliini", "Varsova", "Koneet", 575, 205.0, 4800, 330, 5);
        addTrip(user, volvo, "Praha", "Wien", "Huonekalut", 330, 118.0, 2600, 190, 1);
    }

    private Truck addTruck(AppUser user, String name, String brand, String model, String plate,
                           int hp, int tank, int odometer, int price, String color) {
        TruckForm f = new TruckForm();
        f.setName(name);
        f.setBrand(brand);
        f.setModel(model);
        f.setLicensePlate(plate);
        f.setHorsepower(hp);
        f.setFuelTankLiters(tank);
        f.setOdometerKm(odometer);
        f.setPurchasePrice(price);
        f.setColor(color);
        return truckService.create(f, user);
    }

    private void addTrip(AppUser user, Truck truck, String from, String to, String cargo,
                         int km, double fuel, int income, int fuelCost, int damage) {
        TripForm f = new TripForm();
        f.setTripDate(LocalDate.now().minusDays(km % 9));
        f.setStartCity(from);
        f.setEndCity(to);
        f.setCargo(cargo);
        f.setTruckId(truck.getId());
        f.setDistanceKm(km);
        f.setFuelLiters(fuel);
        f.setIncome(income);
        f.setFuelCost(fuelCost);
        f.setDamagePercent(damage);
        tripService.create(f, user);
    }
}

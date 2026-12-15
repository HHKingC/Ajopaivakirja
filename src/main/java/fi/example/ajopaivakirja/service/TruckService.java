package fi.example.ajopaivakirja.service;

import fi.example.ajopaivakirja.dto.TruckForm;
import fi.example.ajopaivakirja.exception.TruckNotFoundException;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Truck;
import fi.example.ajopaivakirja.repository.TripRepository;
import fi.example.ajopaivakirja.repository.TruckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Autoihin liittyvä liiketoimintalogiikka. */
@Service
public class TruckService {

    private final TruckRepository truckRepository;
    private final TripRepository tripRepository;

    public TruckService(TruckRepository truckRepository, TripRepository tripRepository) {
        this.truckRepository = truckRepository;
        this.tripRepository = tripRepository;
    }

    @Transactional(readOnly = true)
    public List<Truck> findAll(AppUser owner) {
        return truckRepository.findByOwnerOrderByNameAsc(owner);
    }

    /** Hakee auton tai heittää 404-poikkeuksen, jos sitä ei ole / se ei ole käyttäjän. */
    @Transactional(readOnly = true)
    public Truck findOne(Long id, AppUser owner) {
        return truckRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new TruckNotFoundException(id));
    }

    @Transactional
    public Truck create(TruckForm form, AppUser owner) {
        Truck truck = new Truck();
        form.applyTo(truck);
        truck.setOwner(owner);
        return truckRepository.save(truck);
    }

    @Transactional
    public Truck update(Long id, TruckForm form, AppUser owner) {
        Truck truck = findOne(id, owner);
        form.applyTo(truck);
        return truckRepository.save(truck);
    }

    /** Poistaa auton. Auton keikat säilyvät, mutta niistä poistuu auto-valinta. */
    @Transactional
    public void delete(Long id, AppUser owner) {
        Truck truck = findOne(id, owner);
        tripRepository.detachTruck(truck);
        truckRepository.delete(truck);
    }
}

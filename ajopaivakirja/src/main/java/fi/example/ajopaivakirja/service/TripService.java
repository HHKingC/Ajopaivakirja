package fi.example.ajopaivakirja.service;

import fi.example.ajopaivakirja.dto.TripForm;
import fi.example.ajopaivakirja.exception.TripNotFoundException;
import fi.example.ajopaivakirja.exception.TruckNotFoundException;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Trip;
import fi.example.ajopaivakirja.model.Truck;
import fi.example.ajopaivakirja.repository.TripRepository;
import fi.example.ajopaivakirja.repository.TruckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Ajokeikkoihin liittyvä liiketoimintalogiikka. */
@Service
public class TripService {

    private final TripRepository tripRepository;
    private final TruckRepository truckRepository;

    public TripService(TripRepository tripRepository, TruckRepository truckRepository) {
        this.tripRepository = tripRepository;
        this.truckRepository = truckRepository;
    }

    @Transactional(readOnly = true)
    public List<Trip> findAll(AppUser owner) {
        return tripRepository.findByOwnerOrderByTripDateDescIdDesc(owner);
    }

    /** Hakee yksittäisen keikan tai heittää 404-poikkeuksen, jos sitä ei ole / se ei ole käyttäjän. */
    @Transactional(readOnly = true)
    public Trip findOne(Long id, AppUser owner) {
        return tripRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new TripNotFoundException(id));
    }

    @Transactional
    public Trip create(TripForm form, AppUser owner) {
        Trip trip = new Trip();
        form.applyTo(trip);
        trip.setOwner(owner);
        trip.setTruck(resolveTruck(form.getTruckId(), owner));
        return tripRepository.save(trip);
    }

    @Transactional
    public Trip update(Long id, TripForm form, AppUser owner) {
        Trip trip = findOne(id, owner);
        form.applyTo(trip);
        trip.setTruck(resolveTruck(form.getTruckId(), owner));
        return tripRepository.save(trip);
    }

    @Transactional
    public void delete(Long id, AppUser owner) {
        Trip trip = findOne(id, owner);
        tripRepository.delete(trip);
    }

    /**
     * Hakee valitun auton. Auton on kuuluttava samalle käyttäjälle,
     * jotta toisen käyttäjän auton id:tä ei voi käyttää omassa keikassa.
     */
    private Truck resolveTruck(Long truckId, AppUser owner) {
        if (truckId == null) {
            return null;
        }
        return truckRepository.findByIdAndOwner(truckId, owner)
                .orElseThrow(() -> new TruckNotFoundException(truckId));
    }
}

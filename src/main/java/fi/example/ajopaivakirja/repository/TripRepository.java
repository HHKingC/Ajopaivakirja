package fi.example.ajopaivakirja.repository;

import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Trip;
import fi.example.ajopaivakirja.model.Truck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Ajokeikkojen tietokantahaut. Kaikki haut rajataan omistajaan, jotta kuski näkee vain omat keikkansa. */
public interface TripRepository extends JpaRepository<Trip, Long> {

    /** Käyttäjän keikat uusin ensin. */
    List<Trip> findByOwnerOrderByTripDateDescIdDesc(AppUser owner);

    /** Hakee keikan vain, jos se kuuluu annetulle käyttäjälle. */
    Optional<Trip> findByIdAndOwner(Long id, AppUser owner);

    /** Irrottaa auton kaikista keikoista ennen auton poistoa. Keikat säilyvät, mutta ilman autoa. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Trip t set t.truck = null where t.truck = :truck")
    void detachTruck(@Param("truck") Truck truck);
}

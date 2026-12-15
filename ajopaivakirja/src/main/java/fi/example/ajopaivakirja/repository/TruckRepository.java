package fi.example.ajopaivakirja.repository;

import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Truck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Autojen tietokantahaut. Haut rajataan omistajaan. */
public interface TruckRepository extends JpaRepository<Truck, Long> {

    List<Truck> findByOwnerOrderByNameAsc(AppUser owner);

    Optional<Truck> findByIdAndOwner(Long id, AppUser owner);
}

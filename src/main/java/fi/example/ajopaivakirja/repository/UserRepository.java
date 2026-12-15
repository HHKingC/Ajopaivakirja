package fi.example.ajopaivakirja.repository;

import fi.example.ajopaivakirja.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Käyttäjien tietokantahaut. Spring Data luo toteutuksen metodien nimistä. */
public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}

package cm.recensepro.repository;

import cm.recensepro.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {

    Optional<Person> findByNumeroCni(String numeroCni);

    boolean existsByNumeroCni(String numeroCni);

    // Recherche par nom (contient, sans tenir compte de la casse)
    List<Person> findByNomContainingIgnoreCase(String nom);

    // Personnes d'une région : on traverse la relation Person -> Localisation
    List<Person> findByLocalisationRegionIgnoreCase(String region);

    // Personnes d'une localisation précise
    List<Person> findByLocalisationId(Long localisationId);

    // Statistiques simples
    long countByLocalisationRegionIgnoreCase(String region);

    boolean existsByLocalisationId(Long localisationId);
}

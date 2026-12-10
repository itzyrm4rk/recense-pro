package cm.recensepro.repository;

import cm.recensepro.entity.Localisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocalisationRepository extends JpaRepository<Localisation, Long> {

    // Retrouver une localisation exacte (pour éviter les doublons)
    Optional<Localisation> findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
            String region, String departement, String arrondissement, String quartier);

    // Toutes les localisations d'une région
    List<Localisation> findByRegionIgnoreCase(String region);
}

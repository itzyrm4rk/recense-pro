package cm.recensepro.repository;

import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;
import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PersonRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private LocalisationRepository localisationRepository;

    private Localisation sudLoc;
    private Localisation littoralLoc;

    @BeforeEach
    void setUp() {
        personRepository.deleteAll();
        localisationRepository.deleteAll();

        sudLoc = localisationRepository.save(
                new Localisation(null, "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos"));
        littoralLoc = localisationRepository.save(
                new Localisation(null, "Littoral", "Wouri", "Douala 1er", "Bonanjo"));

        personRepository.save(new Person(
                null, "112233445", "MBALLA", "Jean Pierre",
                LocalDate.of(1998, 4, 12), Sexe.MASCULIN, "677112233",
                "Enseignant", SituationMatrimoniale.MARIE, 2, sudLoc
        ));

        personRepository.save(new Person(
                null, "223344556", "NGO", "Clarisse",
                LocalDate.of(1995, 9, 20), Sexe.FEMININ, "699887766",
                "Ingénieure", SituationMatrimoniale.CELIBATAIRE, 0, littoralLoc
        ));
    }

    @Test
    void existsByNumeroCni_ShouldReturnTrueWhenExistsAndFalseOtherwise() {
        assertThat(personRepository.existsByNumeroCni("112233445")).isTrue();
        assertThat(personRepository.existsByNumeroCni("999999999")).isFalse();
    }

    @Test
    void findByLocalisationRegionIgnoreCase_ShouldReturnPersonsOfRegion() {
        List<Person> sudPersons = personRepository.findByLocalisationRegionIgnoreCase("sud");

        assertThat(sudPersons).hasSize(1);
        assertThat(sudPersons.get(0).getNom()).isEqualTo("MBALLA");
        assertThat(sudPersons.get(0).getLocalisation().getQuartier()).isEqualTo("Nko'ovos");
    }

    @Test
    void countByLocalisationRegionIgnoreCase_AndExistsByLocalisationId_ShouldWork() {
        assertThat(personRepository.countByLocalisationRegionIgnoreCase("LITTORAL")).isEqualTo(1L);
        assertThat(personRepository.existsByLocalisationId(sudLoc.getId())).isTrue();
    }
}

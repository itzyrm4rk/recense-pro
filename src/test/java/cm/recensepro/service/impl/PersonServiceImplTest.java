package cm.recensepro.service.impl;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;
import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.repository.PersonRepository;
import cm.recensepro.service.LocalisationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private LocalisationService localisationService;

    @InjectMocks
    private PersonServiceImpl personService;

    private LocalisationRequestDto localisationDto;
    private Localisation localisation;
    private PersonRequestDto personRequestDto;
    private Person person;

    @BeforeEach
    void setUp() {
        localisationDto = new LocalisationRequestDto("Sud", "Mvila", "Ebolowa 1er", "Nko'ovos");
        localisation = new Localisation(1L, "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos");

        personRequestDto = new PersonRequestDto(
                "112233445",
                "Mballa",
                "Jean Pierre",
                LocalDate.of(1998, 4, 12),
                Sexe.MASCULIN,
                "677112233",
                "Enseignant",
                SituationMatrimoniale.MARIE,
                2,
                localisationDto
        );

        person = new Person(
                1L,
                "112233445",
                "MBALLA",
                "Jean Pierre",
                LocalDate.of(1998, 4, 12),
                Sexe.MASCULIN,
                "677112233",
                "Enseignant",
                SituationMatrimoniale.MARIE,
                2,
                localisation
        );
    }

    @Test
    void recenser_ShouldReturnPersonResponse_WhenValid() {
        when(personRepository.existsByNumeroCni("112233445")).thenReturn(false);
        when(localisationService.findOrCreate(localisationDto)).thenReturn(localisation);
        when(personRepository.save(any(Person.class))).thenReturn(person);

        PersonResponseDto result = personService.recenser(personRequestDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNumeroCni()).isEqualTo("112233445");
        assertThat(result.getNom()).isEqualTo("MBALLA");
        assertThat(result.getLocalisation().getRegion()).isEqualTo("Sud");
        verify(personRepository).existsByNumeroCni("112233445");
        verify(localisationService).findOrCreate(localisationDto);
        verify(personRepository).save(any(Person.class));
    }

    @Test
    void recenser_ShouldThrowDuplicateResourceException_WhenCniAlreadyExists() {
        when(personRepository.existsByNumeroCni("112233445")).thenReturn(true);

        assertThatThrownBy(() -> personService.recenser(personRequestDto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("déjà recensée");

        verify(personRepository, never()).save(any());
        verify(localisationService, never()).findOrCreate(any());
    }

    @Test
    void getById_ShouldThrowResourceNotFoundException_WhenPersonNotFound() {
        when(personRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void getByNumeroCni_ShouldReturnPerson_WhenFound() {
        when(personRepository.findByNumeroCni("112233445")).thenReturn(Optional.of(person));

        PersonResponseDto result = personService.getByNumeroCni("112233445");

        assertThat(result.getNom()).isEqualTo("MBALLA");
    }

    @Test
    void getByNumeroCni_ShouldThrowResourceNotFoundException_WhenNotFound() {
        when(personRepository.findByNumeroCni("000000000")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.getByNumeroCni("000000000"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_ShouldThrowDuplicateResourceException_WhenNewCniBelongsToAnotherPerson() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        personRequestDto.setNumeroCni("998877665");
        when(personRepository.existsByNumeroCni("998877665")).thenReturn(true);

        assertThatThrownBy(() -> personService.update(1L, personRequestDto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("déjà utilisée");

        verify(personRepository, never()).save(any());
    }

    @Test
    void update_ShouldReturnUpdatedPerson_WhenValid() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(localisationService.findOrCreate(localisationDto)).thenReturn(localisation);
        when(personRepository.save(any(Person.class))).thenReturn(person);

        PersonResponseDto updated = personService.update(1L, personRequestDto);

        assertThat(updated.getNumeroCni()).isEqualTo("112233445");
        verify(personRepository).save(person);
    }

    @Test
    void delete_ShouldDeletePerson_WhenExists() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));

        personService.delete(1L);

        verify(personRepository).delete(person);
    }

    @Test
    void delete_ShouldThrowResourceNotFoundException_WhenNotFound() {
        when(personRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(personRepository, never()).delete(any());
    }

    @Test
    void queryMethods_ShouldReturnExpectedResults() {
        when(personRepository.findAll()).thenReturn(List.of(person));
        when(personRepository.findByNomContainingIgnoreCase("mba")).thenReturn(List.of(person));
        when(personRepository.findByLocalisationRegionIgnoreCase("Sud")).thenReturn(List.of(person));
        when(localisationService.getById(1L))
                .thenReturn(new LocalisationResponseDto(1L, "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos"));
        when(personRepository.findByLocalisationId(1L)).thenReturn(List.of(person));
        when(personRepository.countByLocalisationRegionIgnoreCase("Sud")).thenReturn(1L);

        assertThat(personService.getAll()).hasSize(1);
        assertThat(personService.searchByNom("mba")).hasSize(1);
        assertThat(personService.getByRegion("Sud")).hasSize(1);
        assertThat(personService.getByLocalisation(1L)).hasSize(1);
        assertThat(personService.countByRegion("Sud")).isEqualTo(1L);
    }
}

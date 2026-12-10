package cm.recensepro.service.impl;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.exception.BusinessException;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.repository.LocalisationRepository;
import cm.recensepro.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalisationServiceImplTest {

    @Mock
    private LocalisationRepository localisationRepository;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private LocalisationServiceImpl localisationService;

    private LocalisationRequestDto requestDto;
    private Localisation localisation;

    @BeforeEach
    void setUp() {
        requestDto = new LocalisationRequestDto("Centre", "Mfoundi", "Yaoundé 1er", "Bastos");
        localisation = new Localisation(1L, "Centre", "Mfoundi", "Yaoundé 1er", "Bastos");
    }

    @Test
    void create_ShouldSaveAndReturnDto_WhenNotDuplicate() {
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        "Centre", "Mfoundi", "Yaoundé 1er", "Bastos"))
                .thenReturn(Optional.empty());
        when(localisationRepository.save(any(Localisation.class))).thenReturn(localisation);

        LocalisationResponseDto result = localisationService.create(requestDto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getQuartier()).isEqualTo("Bastos");
        verify(localisationRepository).save(any(Localisation.class));
    }

    @Test
    void create_ShouldThrowDuplicateResourceException_WhenAlreadyExists() {
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        "Centre", "Mfoundi", "Yaoundé 1er", "Bastos"))
                .thenReturn(Optional.of(localisation));

        assertThatThrownBy(() -> localisationService.create(requestDto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("existe déjà");

        verify(localisationRepository, never()).save(any());
    }

    @Test
    void delete_ShouldThrowBusinessException_WhenLocalisationHasPersons() {
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(localisation));
        when(personRepository.existsByLocalisationId(1L)).thenReturn(true);

        assertThatThrownBy(() -> localisationService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("des personnes sont recensées");

        verify(localisationRepository, never()).delete(any());
    }

    @Test
    void delete_ShouldDelete_WhenLocalisationIsEmpty() {
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(localisation));
        when(personRepository.existsByLocalisationId(1L)).thenReturn(false);

        localisationService.delete(1L);

        verify(localisationRepository).delete(localisation);
    }

    @Test
    void getById_ShouldThrowResourceNotFoundException_WhenMissing() {
        when(localisationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> localisationService.getById(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findOrCreate_ShouldReturnExisting_WhenPresent() {
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        "Centre", "Mfoundi", "Yaoundé 1er", "Bastos"))
                .thenReturn(Optional.of(localisation));

        Localisation result = localisationService.findOrCreate(requestDto);

        assertThat(result.getId()).isEqualTo(1L);
        verify(localisationRepository, never()).save(any());
    }

    @Test
    void findOrCreate_ShouldCreateNew_WhenAbsent() {
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        "Centre", "Mfoundi", "Yaoundé 1er", "Bastos"))
                .thenReturn(Optional.empty());
        when(localisationRepository.save(any(Localisation.class))).thenReturn(localisation);

        Localisation result = localisationService.findOrCreate(requestDto);

        assertThat(result.getId()).isEqualTo(1L);
        verify(localisationRepository).save(any(Localisation.class));
    }

    @Test
    void update_ShouldUpdate_WhenValid() {
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(localisation));
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        "Centre", "Mfoundi", "Yaoundé 1er", "Bastos"))
                .thenReturn(Optional.of(localisation));
        when(localisationRepository.save(localisation)).thenReturn(localisation);

        LocalisationResponseDto res = localisationService.update(1L, requestDto);
        assertThat(res.getId()).isEqualTo(1L);
    }

    @Test
    void update_ShouldThrowDuplicate_WhenAnotherLocalisationMatches() {
        Localisation other = new Localisation(2L, "Centre", "Mfoundi", "Yaoundé 1er", "Bastos");
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(localisation));
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        "Centre", "Mfoundi", "Yaoundé 1er", "Bastos"))
                .thenReturn(Optional.of(other));

        assertThatThrownBy(() -> localisationService.update(1L, requestDto))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void getAllAndGetByRegion_ShouldReturnList() {
        when(localisationRepository.findAll()).thenReturn(List.of(localisation));
        when(localisationRepository.findByRegionIgnoreCase("Centre")).thenReturn(List.of(localisation));

        assertThat(localisationService.getAll()).hasSize(1);
        assertThat(localisationService.getByRegion("Centre")).hasSize(1);
    }
}

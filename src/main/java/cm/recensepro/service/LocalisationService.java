package cm.recensepro.service;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.entity.Localisation;

import java.util.List;

public interface LocalisationService {

    LocalisationResponseDto create(LocalisationRequestDto dto);

    LocalisationResponseDto getById(Long id);

    List<LocalisationResponseDto> getAll();

    List<LocalisationResponseDto> getByRegion(String region);

    LocalisationResponseDto update(Long id, LocalisationRequestDto dto);

    void delete(Long id);

    // Utilisée par PersonService : renvoie la localisation existante ou la crée
    Localisation findOrCreate(LocalisationRequestDto dto);
}

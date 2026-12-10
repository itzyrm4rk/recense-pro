package cm.recensepro.service.impl;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.exception.BusinessException;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.mapper.LocalisationMapper;
import cm.recensepro.repository.LocalisationRepository;
import cm.recensepro.repository.PersonRepository;
import cm.recensepro.service.LocalisationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor // injection par constructeur des champs final
@Transactional
public class LocalisationServiceImpl implements LocalisationService {

    private final LocalisationRepository localisationRepository;
    private final PersonRepository personRepository;

    private Optional<Localisation> findSame(LocalisationRequestDto dto) {
        return localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        dto.getRegion().trim(), dto.getDepartement().trim(),
                        dto.getArrondissement().trim(), dto.getQuartier().trim());
    }

    private Localisation findEntity(Long id) {
        return localisationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Localisation introuvable avec l'id " + id));
    }

    @Override
    public LocalisationResponseDto create(LocalisationRequestDto dto) {
        if (findSame(dto).isPresent()) {
            throw new DuplicateResourceException("Cette localisation existe déjà");
        }
        Localisation saved = localisationRepository.save(LocalisationMapper.toEntity(dto));
        return LocalisationMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LocalisationResponseDto getById(Long id) {
        return LocalisationMapper.toDto(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocalisationResponseDto> getAll() {
        return localisationRepository.findAll().stream()
                .map(LocalisationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocalisationResponseDto> getByRegion(String region) {
        return localisationRepository.findByRegionIgnoreCase(region).stream()
                .map(LocalisationMapper::toDto)
                .toList();
    }

    @Override
    public LocalisationResponseDto update(Long id, LocalisationRequestDto dto) {
        Localisation loc = findEntity(id);
        findSame(dto).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new DuplicateResourceException("Une localisation identique existe déjà");
            }
        });
        LocalisationMapper.updateEntity(loc, dto);
        return LocalisationMapper.toDto(localisationRepository.save(loc));
    }

    @Override
    public void delete(Long id) {
        Localisation loc = findEntity(id);
        if (personRepository.existsByLocalisationId(id)) {
            throw new BusinessException(
                    "Impossible de supprimer : des personnes sont recensées dans cette localisation");
        }
        localisationRepository.delete(loc);
    }

    @Override
    public Localisation findOrCreate(LocalisationRequestDto dto) {
        return findSame(dto)
                .orElseGet(() -> localisationRepository.save(LocalisationMapper.toEntity(dto)));
    }
}

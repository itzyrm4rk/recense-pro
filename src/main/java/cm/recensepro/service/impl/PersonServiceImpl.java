package cm.recensepro.service.impl;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.mapper.PersonMapper;
import cm.recensepro.repository.PersonRepository;
import cm.recensepro.service.LocalisationService;
import cm.recensepro.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final LocalisationService localisationService; // on dépend de l'interface

    private Person findEntity(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Personne introuvable avec l'id " + id));
    }

    private List<PersonResponseDto> toDtoList(List<Person> persons) {
        return persons.stream().map(PersonMapper::toDto).toList();
    }

    @Override
    public PersonResponseDto recenser(PersonRequestDto dto) {
        // Règle 1 : une personne ne se recense qu'une fois
        if (personRepository.existsByNumeroCni(dto.getNumeroCni().trim())) {
            throw new DuplicateResourceException(
                    "La personne avec la CNI " + dto.getNumeroCni() + " est déjà recensée");
        }
        // Règle 2 : on réutilise la localisation si elle existe déjà
        Localisation localisation = localisationService.findOrCreate(dto.getLocalisation());

        Person saved = personRepository.save(PersonMapper.toEntity(dto, localisation));
        return PersonMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonResponseDto getById(Long id) {
        return PersonMapper.toDto(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PersonResponseDto getByNumeroCni(String numeroCni) {
        Person p = personRepository.findByNumeroCni(numeroCni)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune personne recensée avec la CNI " + numeroCni));
        return PersonMapper.toDto(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> getAll() {
        return toDtoList(personRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> searchByNom(String nom) {
        return toDtoList(personRepository.findByNomContainingIgnoreCase(nom));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> getByRegion(String region) {
        return toDtoList(personRepository.findByLocalisationRegionIgnoreCase(region));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> getByLocalisation(Long localisationId) {
        localisationService.getById(localisationId); // lève 404 si absente
        return toDtoList(personRepository.findByLocalisationId(localisationId));
    }

    @Override
    @Transactional(readOnly = true)
    public long countByRegion(String region) {
        return personRepository.countByLocalisationRegionIgnoreCase(region);
    }

    @Override
    public PersonResponseDto update(Long id, PersonRequestDto dto) {
        Person p = findEntity(id);
        String nouvelleCni = dto.getNumeroCni().trim();
        // Si la CNI change, elle ne doit pas appartenir à quelqu'un d'autre
        if (!p.getNumeroCni().equals(nouvelleCni) && personRepository.existsByNumeroCni(nouvelleCni)) {
            throw new DuplicateResourceException("La CNI " + nouvelleCni + " est déjà utilisée");
        }
        Localisation localisation = localisationService.findOrCreate(dto.getLocalisation());
        PersonMapper.updateEntity(p, dto, localisation);
        return PersonMapper.toDto(personRepository.save(p));
    }

    @Override
    public void delete(Long id) {
        personRepository.delete(findEntity(id));
    }
}

package cm.recensepro.service;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;

import java.util.List;

public interface PersonService {

    PersonResponseDto recenser(PersonRequestDto dto);

    PersonResponseDto getById(Long id);

    PersonResponseDto getByNumeroCni(String numeroCni);

    List<PersonResponseDto> getAll();

    List<PersonResponseDto> searchByNom(String nom);

    List<PersonResponseDto> getByRegion(String region);

    List<PersonResponseDto> getByLocalisation(Long localisationId);

    long countByRegion(String region);

    PersonResponseDto update(Long id, PersonRequestDto dto);

    void delete(Long id);
}

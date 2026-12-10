package cm.recensepro.mapper;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;

import java.time.LocalDate;
import java.time.Period;

public final class PersonMapper {

    private PersonMapper() { }

    public static Person toEntity(PersonRequestDto dto, Localisation localisation) {
        Person p = new Person();
        updateEntity(p, dto, localisation);
        return p;
    }

    public static void updateEntity(Person p, PersonRequestDto dto, Localisation localisation) {
        p.setNumeroCni(dto.getNumeroCni().trim());
        p.setNom(dto.getNom().trim().toUpperCase());
        p.setPrenom(dto.getPrenom().trim());
        p.setDateNaissance(dto.getDateNaissance());
        p.setSexe(dto.getSexe());
        p.setTelephone(dto.getTelephone());
        p.setProfession(dto.getProfession());
        p.setSituationMatrimoniale(dto.getSituationMatrimoniale());
        p.setNombreEnfants(dto.getNombreEnfants() == null ? 0 : dto.getNombreEnfants());
        p.setLocalisation(localisation);
    }

    public static PersonResponseDto toDto(Person p) {
        PersonResponseDto dto = new PersonResponseDto();
        dto.setId(p.getId());
        dto.setNumeroCni(p.getNumeroCni());
        dto.setNom(p.getNom());
        dto.setPrenom(p.getPrenom());
        dto.setDateNaissance(p.getDateNaissance());
        dto.setAge(Period.between(p.getDateNaissance(), LocalDate.now()).getYears());
        dto.setSexe(p.getSexe());
        dto.setTelephone(p.getTelephone());
        dto.setProfession(p.getProfession());
        dto.setSituationMatrimoniale(p.getSituationMatrimoniale());
        dto.setNombreEnfants(p.getNombreEnfants());
        dto.setLocalisation(LocalisationMapper.toDto(p.getLocalisation()));
        return dto;
    }
}

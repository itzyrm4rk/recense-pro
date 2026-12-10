package cm.recensepro.mapper;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.entity.Localisation;

public final class LocalisationMapper {

    private LocalisationMapper() { } // classe utilitaire : pas d'instance

    public static Localisation toEntity(LocalisationRequestDto dto) {
        Localisation loc = new Localisation();
        loc.setRegion(dto.getRegion().trim());
        loc.setDepartement(dto.getDepartement().trim());
        loc.setArrondissement(dto.getArrondissement().trim());
        loc.setQuartier(dto.getQuartier().trim());
        return loc;
    }

    public static LocalisationResponseDto toDto(Localisation loc) {
        return new LocalisationResponseDto(
                loc.getId(),
                loc.getRegion(),
                loc.getDepartement(),
                loc.getArrondissement(),
                loc.getQuartier()
        );
    }

    public static void updateEntity(Localisation loc, LocalisationRequestDto dto) {
        loc.setRegion(dto.getRegion().trim());
        loc.setDepartement(dto.getDepartement().trim());
        loc.setArrondissement(dto.getArrondissement().trim());
        loc.setQuartier(dto.getQuartier().trim());
    }
}

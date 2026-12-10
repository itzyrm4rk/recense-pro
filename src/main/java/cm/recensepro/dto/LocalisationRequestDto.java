package cm.recensepro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Données requises pour créer ou associer une localisation au Cameroun")
public class LocalisationRequestDto {

    @Schema(description = "Région administrative du Cameroun", example = "Sud", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "La région est obligatoire")
    private String region;

    @Schema(description = "Département", example = "Mvila", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Le département est obligatoire")
    private String departement;

    @Schema(description = "Arrondissement", example = "Ebolowa 1er", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "L'arrondissement est obligatoire")
    private String arrondissement;

    @Schema(description = "Quartier ou village", example = "Nko'ovos", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Le quartier est obligatoire")
    private String quartier;
}

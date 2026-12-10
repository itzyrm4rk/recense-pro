package cm.recensepro.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Format standardisé des réponses d'erreur de l'API")
public class ErrorResponse {

    @Schema(description = "Horodatage de l'erreur", example = "2026-12-10T15:51:43")
    private LocalDateTime timestamp;

    @Schema(description = "Code statut HTTP", example = "400")
    private int status;

    @Schema(description = "Message d'erreur principal", example = "Données invalides")
    private String message;

    @Schema(description = "Chemin de la requête HTTP", example = "/api/v1/persons")
    private String path;

    @Schema(description = "Détail des erreurs de validation par champ (optionnel)")
    private Map<String, String> errors; // détail par champ (validation)
}

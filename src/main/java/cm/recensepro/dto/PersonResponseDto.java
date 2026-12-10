package cm.recensepro.dto;

import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Informations détaillées d'une personne recensée")
public class PersonResponseDto {

    @Schema(description = "Identifiant unique de la personne", example = "1")
    private Long id;

    @Schema(description = "Numéro de CNI", example = "112233445")
    private String numeroCni;

    @Schema(description = "Nom en majuscules", example = "MBALLA")
    private String nom;

    @Schema(description = "Prénom(s)", example = "Jean Pierre")
    private String prenom;

    @Schema(description = "Date de naissance", example = "1998-04-12")
    private LocalDate dateNaissance;

    @Schema(description = "Âge calculé à partir de la date de naissance", example = "28")
    private int age;

    @Schema(description = "Sexe", example = "MASCULIN")
    private Sexe sexe;

    @Schema(description = "Téléphone camerounais", example = "677112233")
    private String telephone;

    @Schema(description = "Profession", example = "Enseignant")
    private String profession;

    @Schema(description = "Situation matrimoniale", example = "MARIE")
    private SituationMatrimoniale situationMatrimoniale;

    @Schema(description = "Nombre d'enfants", example = "2")
    private Integer nombreEnfants;

    @Schema(description = "Localisation associée")
    private LocalisationResponseDto localisation;
}

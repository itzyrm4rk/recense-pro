package cm.recensepro.controller;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.exception.ErrorResponse;
import cm.recensepro.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
@Tag(name = "Personnes", description = "Endpoints de recensement, consultation, recherche, modification et suppression des citoyens")
public class PersonController {

    private final PersonService personService;

    @Operation(summary = "Recenser une personne",
            description = "Enregistre un nouveau citoyen avec sa localisation. Réutilise la localisation si elle existe déjà et refuse les doublons de CNI.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Personne recensée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données de validation invalides ou JSON illisible",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Numéro de CNI déjà recensé",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<PersonResponseDto> recenser(@Valid @RequestBody PersonRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personService.recenser(dto));
    }

    @Operation(summary = "Lister toutes les personnes",
            description = "Retourne la liste complète des citoyens recensés.")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<PersonResponseDto>> getAll() {
        return ResponseEntity.ok(personService.getAll());
    }

    @Operation(summary = "Consulter une personne par ID",
            description = "Retourne les détails d'un citoyen recensé à partir de son identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personne trouvée"),
            @ApiResponse(responseCode = "404", description = "Personne introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PersonResponseDto> getById(
            @Parameter(description = "Identifiant de la personne", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(personService.getById(id));
    }

    @Operation(summary = "Rechercher une personne par numéro de CNI",
            description = "Retourne les informations du citoyen correspondant au numéro de CNI fourni.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personne trouvée"),
            @ApiResponse(responseCode = "404", description = "Aucune personne trouvée avec cette CNI",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/cni/{numeroCni}")
    public ResponseEntity<PersonResponseDto> getByCni(
            @Parameter(description = "Numéro de CNI du citoyen", example = "112233445")
            @PathVariable String numeroCni) {
        return ResponseEntity.ok(personService.getByNumeroCni(numeroCni));
    }

    @Operation(summary = "Rechercher des personnes par nom",
            description = "Recherche insensible à la casse sur le nom (contient).")
    @ApiResponse(responseCode = "200", description = "Résultats de recherche retournés")
    @GetMapping("/search")
    public ResponseEntity<List<PersonResponseDto>> searchByNom(
            @Parameter(description = "Extrait du nom à rechercher", example = "mba")
            @RequestParam String nom) {
        return ResponseEntity.ok(personService.searchByNom(nom));
    }

    @Operation(summary = "Lister les personnes d'une région",
            description = "Retourne tous les citoyens résidant dans la région spécifiée (insensible à la casse).")
    @ApiResponse(responseCode = "200", description = "Liste des personnes de la région")
    @GetMapping("/region/{region}")
    public ResponseEntity<List<PersonResponseDto>> getByRegion(
            @Parameter(description = "Nom de la région", example = "Sud")
            @PathVariable String region) {
        return ResponseEntity.ok(personService.getByRegion(region));
    }

    @Operation(summary = "Compter les personnes recensées par région",
            description = "Retourne le nombre total de citoyens recensés dans une région donnée.")
    @ApiResponse(responseCode = "200", description = "Statistique retournée avec succès")
    @GetMapping("/region/{region}/count")
    public ResponseEntity<Map<String, Object>> countByRegion(
            @Parameter(description = "Nom de la région", example = "Sud")
            @PathVariable String region) {
        return ResponseEntity.ok(Map.of(
                "region", region,
                "nombrePersonnes", personService.countByRegion(region)));
    }

    @Operation(summary = "Lister les personnes d'une localisation",
            description = "Retourne les citoyens associés à une localisation précise.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des personnes de la localisation"),
            @ApiResponse(responseCode = "404", description = "Localisation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/localisation/{localisationId}")
    public ResponseEntity<List<PersonResponseDto>> getByLocalisation(
            @Parameter(description = "Identifiant de la localisation", example = "1")
            @PathVariable Long localisationId) {
        return ResponseEntity.ok(personService.getByLocalisation(localisationId));
    }

    @Operation(summary = "Modifier une personne",
            description = "Met à jour les données personnelles et la localisation d'un citoyen existant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personne mise à jour avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Personne introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La nouvelle CNI est déjà utilisée par une autre personne",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<PersonResponseDto> update(
            @Parameter(description = "Identifiant de la personne", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PersonRequestDto dto) {
        return ResponseEntity.ok(personService.update(id, dto));
    }

    @Operation(summary = "Supprimer une personne",
            description = "Supprime un citoyen recensé de la base de données.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Personne supprimée"),
            @ApiResponse(responseCode = "404", description = "Personne introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant de la personne", example = "1")
            @PathVariable Long id) {
        personService.delete(id);
        return ResponseEntity.noContent().build(); // 204
    }
}

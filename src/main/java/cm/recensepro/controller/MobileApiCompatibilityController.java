package cm.recensepro.controller;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import cm.recensepro.service.LocalisationService;
import cm.recensepro.service.PersonService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur de compatibilité pour le client mobile Android (/api/v1/personnes avec localisationID).
 * Masqué de la spécification OpenAPI principale (/api/v1/persons) afin de préserver la doc du TP 1.
 */
@Hidden
@RestController
@RequestMapping("/api/v1/personnes")
@RequiredArgsConstructor
public class MobileApiCompatibilityController {

    private final PersonService personService;
    private final LocalisationService localisationService;

    @PostMapping
    public ResponseEntity<PersonResponseDto> recenser(@Valid @RequestBody MobilePersonRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personService.recenser(toPersonRequestDto(dto)));
    }

    @GetMapping
    public ResponseEntity<List<PersonResponseDto>> getAll() {
        return ResponseEntity.ok(personService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(personService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<PersonResponseDto>> searchByNom(@RequestParam String nom) {
        return ResponseEntity.ok(personService.searchByNom(nom));
    }

    @GetMapping("/region/{region}/count")
    public ResponseEntity<Map<String, Object>> countByRegion(@PathVariable String region) {
        return ResponseEntity.ok(Map.of(
                "region", region,
                "nombrePersonnes", personService.countByRegion(region)));
    }

    @GetMapping("/localisation/{localisationId}")
    public ResponseEntity<List<PersonResponseDto>> getByLocalisation(@PathVariable Long localisationId) {
        return ResponseEntity.ok(personService.getByLocalisation(localisationId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponseDto> update(@PathVariable Long id,
                                                    @Valid @RequestBody MobilePersonRequestDto dto) {
        return ResponseEntity.ok(personService.update(id, toPersonRequestDto(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        personService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private PersonRequestDto toPersonRequestDto(MobilePersonRequestDto dto) {
        LocalisationResponseDto loc = localisationService.getById(dto.getLocalisationID());
        LocalisationRequestDto locReq = new LocalisationRequestDto(
                loc.getRegion(), loc.getDepartement(), loc.getArrondissement(), loc.getQuartier());
        return new PersonRequestDto(
                dto.getNumeroCni(),
                dto.getNom(),
                dto.getPrenom(),
                dto.getDateNaissance(),
                dto.getSexe(),
                dto.getTelephone(),
                dto.getProfession(),
                dto.getSituationMatrimoniale(),
                dto.getNombreEnfants(),
                locReq
        );
    }

    @Data
    public static class MobilePersonRequestDto {
        @NotBlank(message = "Le numéro de CNI est obligatoire")
        @Size(min = 9, max = 20, message = "Le numéro de CNI doit contenir entre 9 et 20 caractères")
        private String numeroCni;

        @NotBlank(message = "Le nom est obligatoire")
        private String nom;

        @NotBlank(message = "Le prénom est obligatoire")
        private String prenom;

        @NotNull(message = "La date de naissance est obligatoire")
        @Past(message = "La date de naissance doit être dans le passé")
        private LocalDate dateNaissance;

        @NotNull(message = "Le sexe est obligatoire (MASCULIN ou FEMININ)")
        private Sexe sexe;

        @Pattern(regexp = "^6\\d{8}$", message = "Le téléphone doit contenir 9 chiffres et commencer par 6")
        private String telephone;

        private String profession;
        private SituationMatrimoniale situationMatrimoniale;

        @Min(value = 0, message = "Le nombre d'enfants ne peut pas être négatif")
        private Integer nombreEnfants;

        @NotNull(message = "La localisation est obligatoire")
        private Long localisationID;
    }
}

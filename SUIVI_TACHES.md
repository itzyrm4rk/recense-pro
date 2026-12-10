# Suivi des tâches — Projet API « Recense Pro » (Spring Boot)

> **Dossier du projet** : `C:\Users\MARC DIDIER\.gemini\antigravity\scratch\recense-pro`  
> **JDK configuré** : `C:\Program Files\Java\jdk-17` (Java 17)  
> **Android SDK (client mobile éventuel)** : `C:\Android\Sdk`  
> **Base de données cible** : MySQL (`recense_pro_db` sur `localhost:3306`)

---

## Étape 0 — Création et configuration du projet
- [x] **0.1** Générer le projet Maven Spring Boot 3.5.3 (Java 17, `cm.recensepro`, `recense-pro`) avec les dépendances : Spring Web, Spring Data JPA, MySQL Driver, Validation, Lombok, DevTools (+ H2 pour les tests, Springdoc OpenAPI, JaCoCo)
- [ ] **0.2** Créer la base de données MySQL `recense_pro_db` (`utf8mb4_unicode_ci`) — script prêt dans `database/init.sql` *(à exécuter dans votre MySQL local après avoir renseigné votre mot de passe `root` dans `application.properties`)*
- [x] **0.3** Configurer `src/main/resources/application.properties` *(adapter `spring.datasource.password` si votre MySQL utilise un mot de passe)*
- [x] **0.4** Créer l'arborescence des packages (`entity`, `entity.enums`, `repository`, `dto`, `mapper`, `exception`, `service`, `service.impl`, `controller`, `config`)
- [x] **0.5** Initialiser le dépôt Git (`git init`) et faire le commit initial

## Étape 1 — Les entités (`entity`)
- [x] **1.1** Créer les énumérations `Sexe` (`MASCULIN`, `FEMININ`) et `SituationMatrimoniale` (`CELIBATAIRE`, `MARIE`, `DIVORCE`, `VEUF`)
- [x] **1.2** Créer l'entité `Localisation` avec contrainte d'unicité sur `(region, departement, arrondissement, quartier)`
- [x] **1.3** Créer l'entité `Person` avec `@ManyToOne` vers `Localisation`, `@Enumerated(EnumType.STRING)` et `numero_cni` unique
- [x] **1.4** Commit Git : `feat: ajout des entites Person, Localisation et enums`

## Étape 2 — Les repositories (`repository`)
- [x] **2.1** Créer `LocalisationRepository` (`findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase`, `findByRegionIgnoreCase`)
- [x] **2.2** Créer `PersonRepository` (`findByNumeroCni`, `existsByNumeroCni`, `findByNomContainingIgnoreCase`, `findByLocalisationRegionIgnoreCase`, `findByLocalisationId`, `countByLocalisationRegionIgnoreCase`, `existsByLocalisationId`)
- [x] **2.3** Commit Git : `feat: ajout des repositories JPA`

## Étape 3 — Les DTO (`dto`)
- [x] **3.1** Créer `LocalisationRequestDto` avec validations `@NotBlank`
- [x] **3.2** Créer `LocalisationResponseDto`
- [x] **3.3** Créer `PersonRequestDto` avec validations (`@NotBlank`, `@Size`, `@Past`, `@Pattern(regexp = "^6\\d{8}$")`, `@Min(0)`, `@Valid`)
- [x] **3.4** Créer `PersonResponseDto` avec champ calculé `age`
- [x] **3.5** Commit Git : `feat: ajout des DTO de requete et reponse avec validation`

## Étape 4 — Les mappers (`mapper`)
- [x] **4.1** Créer `LocalisationMapper` (`toEntity`, `toDto`, `updateEntity`)
- [x] **4.2** Créer `PersonMapper` (`toEntity`, `updateEntity`, `toDto` avec calcul d'âge via `Period.between`)
- [x] **4.3** Commit Git : `feat: ajout des mappers LocalisationMapper et PersonMapper`

## Étape 5 — Les exceptions (`exception`)
- [x] **5.1** Créer `ResourceNotFoundException`, `DuplicateResourceException`, `BusinessException`
- [x] **5.2** Créer `ErrorResponse`
- [x] **5.3** Créer `GlobalExceptionHandler` (`@RestControllerAdvice`) gérant 404, 409, 400 (métier, `@Valid`, JSON illisible) et 500
- [x] **5.4** Commit Git : `feat: ajout des exceptions metier et du gestionnaire global`

## Étape 6 — Les services (`service` & `service.impl`)
- [x] **6.1** Créer l'interface `LocalisationService` et `LocalisationServiceImpl` (anti-doublon, protection suppression si habitée, `findOrCreate`)
- [x] **6.2** Créer l'interface `PersonService` et `PersonServiceImpl` (règles CNI unique, réutilisation localisation, CRUD + recherches + count)
- [x] **6.3** Commit Git : `feat: ajout des services metier Person et Localisation`

## Étape 7 — Les contrôleurs REST (`controller`)
- [x] **7.1** Créer `PersonController` (`/api/v1/persons`) avec les 10 endpoints
- [x] **7.2** Créer `LocalisationController` (`/api/v1/localisations`) avec les 6 endpoints
- [x] **7.3** Commit Git : `feat: ajout des controleurs REST Person et Localisation`

## Étape 8 — Vérification & Collection Postman
- [x] **8.1** Vérifier les 10 scénarios de test de bout en bout via `RecenseProIntegrationTest` (H2 + `MockMvc`, 10/10 validés)
- [ ] **8.1b** *(Optionnel en local)* Démarrer avec MySQL (`mvnw.cmd spring-boot:run`) et importer `recense-pro.postman_collection.json` dans Postman pour la démonstration
- [x] **8.2** Créer la collection Postman exportée (`recense-pro.postman_collection.json`) + jeu de données de 12 personnes sur 8 régions du Cameroun (`database/seed.sql`)
- [x] **8.3** Commit Git : `chore: ajout de la collection Postman et des scripts SQL`

## Travail de recherche personnelle — Partie A : Tests automatisés
- [x] **A.1** Configurer H2 en mémoire dans `src/test/resources/application.properties` et le plugin JaCoCo dans `pom.xml`
- [x] **A.2** Écrire `PersonServiceImplTest` (Mockito, 10 tests : succès, CNI doublon 409, introuvable 404, update CNI déjà prise, suppression, requêtes)
- [x] **A.3** Écrire `LocalisationServiceImplTest` (Mockito, 10 tests dont suppression refusée si habitée -> `BusinessException`)
- [x] **A.4** Écrire `PersonRepositoryTest` (`@DataJpaTest` + H2 : `existsByNumeroCni`, `findByLocalisationRegionIgnoreCase`, etc.)
- [x] **A.5** Écrire `PersonControllerTest` (`@WebMvcTest` + `MockMvc` : codes 201, 400 validation, 404, 409)
- [x] **A.6** Exécuter `mvnw.cmd verify` : 30 tests passés (0 échec), couverture JaCoCo sur `service.impl` : **96,6 % des lignes** (57/59 lignes, seuil requis ≥ 70 %) dans `target/site/jacoco/index.html`
- [x] **A.7** Commit Git : `test: ajout des tests unitaires, repository, WebMvc, integration et JaCoCo`

## Travail de recherche personnelle — Partie B : Documentation OpenAPI / Swagger & Rapport
- [x] **B.1** Ajouter `springdoc-openapi-starter-webmvc-ui` (`2.8.6`) dans `pom.xml` et créer `OpenApiConfig` (bean `OpenAPI` : titre, version, description, contact)
- [x] **B.2** Documenter tous les endpoints (`@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`) et les DTO (`@Schema` avec exemples camerounais)
- [x] **B.3** Exporter `openapi.json` à la racine du dépôt
- [x] **B.4** Rédiger `README.md` complet (présentation, prérequis, installation, lancement, Swagger UI, exemples `curl`)
- [x] **B.5** Rédiger le rapport de recherche (`RAPPORT_RECHERCHE.md` répondant à toutes les questions Parties A & B)
- [ ] **B.5b** *(À faire par l'étudiant)* Exporter `RAPPORT_RECHERCHE.md` en PDF (avec capture d'écran du rapport `target/site/jacoco/index.html`) et pousser sur GitHub (`recense-pro-<nom1>-<nom2>`)
- [x] **B.6** Commit Git : `docs: integration Swagger OpenAPI, openapi.json, README et rapport`

# Rapport de Recherche Personnelle — Projet API « Recense Pro »

**Thème :** Tests automatisés et Documentation OpenAPI / Swagger d'une API REST Spring Boot 3  
**Contexte :** Modernisation du recensement en ligne pour le BUCREP (Cameroun)  
**Stack technique :** Java 17, Spring Boot 3.5, Spring Data JPA, MySQL 8, H2, JUnit 5, Mockito, AssertJ, JaCoCo, Springdoc OpenAPI

---

## Introduction

Dans le cadre du TP « Recense Pro », nous avons conçu et implémenté une API REST en couches (`entity` → `repository` → `dto` → `mapper` → `service` → `controller`) permettant aux citoyens camerounais de se recenser en ligne. Au-delà du développement fonctionnel, une API destinée à une utilisation en production doit être **fiable** (vérifiée automatiquement contre les régressions) et **documentée** (facile à comprendre et à consommer par les équipes frontend web ou mobile Android).

Ce rapport présente les résultats de notre recherche personnelle et leur mise en œuvre dans le dépôt **Recense Pro**, en deux volets :
- **Partie A :** Les tests automatisés et la couverture de code.
- **Partie B :** La documentation interactive OpenAPI / Swagger.

---

## Partie A — Les tests automatisés

### 1. Test unitaire, test d'intégration et test de bout en bout (Pyramide des tests)

La **pyramide des tests** (introduite par Mike Cohn) modélise la répartition idéale des tests selon leur coût, leur vitesse et leur portée :

```
        /  E2E  \          <- Lents, coûteux, peu nombreux (Bout en bout)
       /---------\
      /Intégration\        <- Moyens, vérifient l'assemblage de composants
     /-------------\
    / Tests Unitaires\     <- Rapides, isolés, très nombreux (Base)
   /-------------------\
```

| Type de test | Portée | Dépendances | Vitesse & Coût | Exemple dans Recense Pro |
| :--- | :--- | :--- | :--- | :--- |
| **Test unitaire (TU)** | Une seule classe ou méthode isolée (ex. `PersonServiceImpl`) | Simulées via des *mocks* (aucune BDD, aucun serveur web) | Très rapide (millisecondes), coût faible | `PersonServiceImplTest`, `LocalisationServiceImplTest` |
| **Test d'intégration (TI)** | Interaction entre plusieurs couches ou avec l'infrastructure (ORM + BDD, couche Web + sérialisation JSON) | Contexte Spring partiel (`@DataJpaTest`, `@WebMvcTest`) ou complet (`@SpringBootTest`), base H2 | Modérée (quelques secondes) | `PersonRepositoryTest` (JPA + H2), `PersonControllerTest` (MockMvc + Validation) |
| **Test de bout en bout (E2E)** | Parcours utilisateur complet sur l'application démarrée | Base réelle, serveur HTTP, appels réseaux complets | Lent, fragile, coût élevé | Scénarios exécutés via Postman contre l'API sur le port `8080` |

**Principe clé :** La majorité des tests doivent être unitaires (base large), complétés par des tests d'intégration ciblés sur les points de jonction (requêtes SQL, contrôleurs HTTP) et quelques tests E2E pour valider les flux critiques.

---

### 2. Contenu de `spring-boot-starter-test` : JUnit 5, Mockito et AssertJ

Le starter `spring-boot-starter-test` regroupe les bibliothèques standards de test pour Spring Boot sans avoir à gérer leurs versions individuellement :

- **JUnit 5 (JUnit Jupiter) :** Le moteur d'exécution et le framework de structuration des tests (`@Test`, `@BeforeEach`, `@DisplayName`, cycle de vie, assertions basiques).
- **Mockito :** Le framework de *mocking* permettant de créer des doublures (*mocks*) pour isoler la classe testée de ses dépendances (repositories, services externes).
- **AssertJ :** Une bibliothèque d'assertions fluides et expressives (`assertThat(result.getNom()).isEqualTo("MBALLA")`, `assertThatThrownBy(...)`), bien plus lisibles et riches que les assertions classiques de JUnit.
- **Autres outils inclus :** Spring Test (`MockMvc`, `@SpringBootTest`, `@WebMvcTest`, `@DataJpaTest`), Hamcrest, JSONassert, JsonPath.

---

### 3. Le concept de *mock* et les annotations/méthodes Mockito

Un **mock** est un objet factice qui simule le comportement d'une dépendance réelle (par exemple `PersonRepository`) afin de tester une classe (par exemple `PersonServiceImpl`) en isolation totale, sans accéder à la base de données.

- **`@Mock` :** Crée une instance factice de la dépendance (ex. `@Mock private PersonRepository personRepository;`). Par défaut, ses méthodes retournent des valeurs vides (`false`, `0`, `null`, `Optional.empty()`).
- **`@InjectMocks` :** Instancie la classe à tester (ex. `PersonServiceImpl`) et y injecte automatiquement les objets annotés `@Mock` via son constructeur ou ses champs.
- **`when(...).thenReturn(...)` :** Définit le comportement simulé (*stubbing*). Exemple : `when(personRepository.existsByNumeroCni("112233445")).thenReturn(true);` simule le fait qu'une CNI existe déjà en base pour tester la levée de `DuplicateResourceException`.
- **`verify(...)` :** Vérifie après exécution que la méthode testée a bien interagi (ou *n'a pas* interagi) avec le mock. Exemple : `verify(personRepository, never()).save(any());` confirme qu'aucune sauvegarde n'est tentée en cas de CNI en double.

---

### 4. Comparaison entre `@SpringBootTest`, `@WebMvcTest` et `@DataJpaTest`

| Annotation | Ce qu'elle charge | Vitesse | Quand l'utiliser ? |
| :--- | :--- | :--- | :--- |
| **`@SpringBootTest`** | L'intégralité du contexte Spring (tous les contrôleurs, services, repositories, configuration JPA) | Lente | Pour vérifier le câblage global de l'application (`contextLoads()`) ou réaliser des tests d'intégration complets |
| **`@WebMvcTest`** | Uniquement la couche Web MVC (contrôleurs, `@RestControllerAdvice`, filtres, sérialisation Jackson, validation `@Valid`). Les services doivent être mockés (`@MockitoBean`) | Rapide | Pour tester les routes HTTP, les statuts (`201`, `400`, `404`, `409`), la validation des DTO et le format JSON |
| **`@DataJpaTest`** | Uniquement la couche de persistance JPA (entités, repositories, EntityManager, base H2 embarquée par défaut, transactions annulées après chaque test) | Rapide | Pour tester les méthodes dérivées (`findByLocalisationRegionIgnoreCase`), requêtes JPQL/SQL et contraintes d'unicité |

---

### 5. Utilisation d'une base H2 en mémoire pour les tests

**Pourquoi H2 ?**
1. **Rapidité :** Les données vivent en RAM, sans écriture disque ni connexion réseau vers un serveur MySQL externe.
2. **Isolation et reproductibilité :** Chaque lancement de test repart d'une base vierge (`create-drop`), évitant les conflits de données résiduelles.
3. **Portabilité (CI/CD) :** Les tests `mvn test` passent sur n'importe quelle machine ou serveur d'intégration continue sans nécessiter l'installation de MySQL.

**Configuration dans `src/test/resources/application.properties` :**
En ajoutant la dépendance `com.h2database:h2` (`<scope>test</scope>`) dans `pom.xml`, on configure :
```properties
spring.datasource.url=jdbc:h2:mem:recense_pro_test_db;DB_CLOSE_DELAY=-1;MODE=MySQL
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
```
L'option `MODE=MySQL` permet à H2 d'émuler le dialecte SQL de MySQL.

---

### 6. Couverture de code et mesure avec JaCoCo

La **couverture de code** (*code coverage*) mesure le pourcentage du code source de production réellement exécuté pendant la suite de tests (lignes, instructions, branches `if/else`, méthodes). Elle permet d'identifier les chemins métier non testés, bien qu'elle ne remplace pas la pertinence des assertions.

**Mesure avec JaCoCo :**
On configure le plugin `jacoco-maven-plugin` dans `pom.xml` avec les goals `prepare-agent` (avant les tests) et `report` (après `test`), ainsi qu'une règle `check` pour imposer un seuil minimal (ex. ≥ 70 % sur `cm.recensepro.service.*`).  
L'exécution de `mvnw.cmd test` (ou `mvnw.cmd verify`) génère le rapport HTML interactif dans `target/site/jacoco/index.html`.

### Mise en œuvre dans le dépôt
- `PersonServiceImplTest` : tests Mockito couvrant le recensement réussi, la CNI en double (`409`), la personne introuvable (`404`), la mise à jour avec CNI déjà utilisée, la suppression et les requêtes de recherche.
- `LocalisationServiceImplTest` : tests Mockito incluant la création, les doublons, `findOrCreate`, et le refus de suppression d'une localisation habitée (`BusinessException`).
- `PersonRepositoryTest` : tests `@DataJpaTest` + H2 vérifiant `existsByNumeroCni`, `findByLocalisationRegionIgnoreCase`, `countByLocalisationRegionIgnoreCase` et `existsByLocalisationId`.
- `PersonControllerTest` : tests `@WebMvcTest` + `MockMvc` vérifiant les statuts HTTP `201`, `400` (validation DTO), `404` et `409`.

---

## Partie B — La documentation de l'API

### 1. Spécification OpenAPI et lien avec Swagger

- **OpenAPI (OAS — OpenAPI Specification)** est un standard ouvert (sous l'égide de la Linux Foundation) qui décrit de manière formelle et indépendante du langage une API REST (endpoints, paramètres, corps JSON, codes de réponse, schémas de données) dans un fichier JSON ou YAML.
- **Swagger** désignait historiquement la spécification originale (Swagger 2.0) avant qu'elle ne soit renommée *OpenAPI* à partir de la version 3.0. Aujourd'hui, **Swagger** fait référence à la suite d'outils construite autour d'OpenAPI (notamment **Swagger UI** pour explorer et tester l'API dans le navigateur, et **Swagger Editor**).

---

### 2. Bibliothèque et dépendance Maven pour Spring Boot 3

Pour générer automatiquement la spécification OpenAPI 3 et servir Swagger UI dans une application Spring Boot 3, on utilise la bibliothèque **Springdoc OpenAPI** (`org.springdoc`).

Dépendance à ajouter dans `pom.xml` :
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.6</version>
</dependency>
```

---

### 3. Adresses d'accès à Swagger UI et au fichier JSON OpenAPI

Une fois l'application démarrée sur le port `8080`, `springdoc-openapi` expose par défaut :
- **Interface interactive Swagger UI :** `http://localhost:8080/swagger-ui.html` (redirige vers `/swagger-ui/index.html`)
- **Spécification OpenAPI au format JSON :** `http://localhost:8080/v3/api-docs`

---

### 4. Rôle des annotations OpenAPI / Swagger

- **`@Tag`** *(sur un contrôleur)* : Regroupe les endpoints sous une catégorie logique dans Swagger UI (ex. `@Tag(name = "Personnes", description = "Recensement et recherche des citoyens")`).
- **`@Operation`** *(sur une méthode de contrôleur)* : Décrit l'action d'un endpoint via `summary` (titre court) et `description` (explication détaillée des règles métier).
- **`@ApiResponse` / `@ApiResponses`** *(sur une méthode)* : Documente les différents codes HTTP possibles (`201`, `200`, `204`, `400`, `404`, `409`) et leur signification.
- **`@Parameter`** *(sur un `@PathVariable` ou `@RequestParam`)* : Documente un paramètre d'URL ou de requête avec sa description et un exemple (ex. `@Parameter(description = "Numéro de CNI du citoyen", example = "112233445")`).
- **`@Schema`** *(sur les DTO et leurs attributs)* : Enrichit les modèles de données affichés dans Swagger UI avec une description et un exemple réaliste (ex. `@Schema(description = "Nom de famille du citoyen", example = "MBALLA")`).

---

### 5. Configuration globale via le bean `OpenAPI`

On crée une classe `@Configuration` (`OpenApiConfig.java`) qui expose un bean `OpenAPI` définissant les métadonnées générales de l'API (titre, version, description, contact BUCREP) :

```java
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI recenseProOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Recense Pro — BUCREP")
                        .version("1.0.0")
                        .description("API REST de recensement en ligne des citoyens camerounais")
                        .contact(new Contact()
                                .name("Équipe Backend Recense Pro")
                                .email("contact@recensepro.cm")));
    }
}
```

### Mise en œuvre dans le dépôt
- Classe `cm.recensepro.config.OpenApiConfig` configurée.
- Annotations `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter` ajoutées sur `PersonController` et `LocalisationController`.
- Annotations `@Schema` avec exemples camerounais ajoutées sur tous les DTO (`PersonRequestDto`, `PersonResponseDto`, `LocalisationRequestDto`, `LocalisationResponseDto`, `ErrorResponse`).
- Export du fichier `openapi.json` et rédaction du `README.md`.

---

## Conclusion

L'alliance de **tests automatisés multi-niveaux** (unitaires Mockito, persistance `@DataJpaTest` avec H2, Web `@WebMvcTest` avec `MockMvc`, suivis par JaCoCo) et d'une **documentation OpenAPI vivante** générée directement depuis le code garantit à l'API **Recense Pro** robustesse, maintenabilité et facilité d'intégration pour les applications clientes (web ou mobile Android).

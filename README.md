# Recense Pro — API REST de Recensement en Ligne (BUCREP)

API REST développée avec **Java 17** et **Spring Boot 3** permettant aux citoyens camerounais de se recenser en ligne avec leurs informations personnelles et leur lieu de résidence (`Localisation`).

---

## Prérequis

- **JDK 17+** (ex. `C:\Program Files\Java\jdk-17`)
- **MySQL 8+** (XAMPP, WAMP ou Laragon)
- **Maven** (ou le wrapper inclus `mvnw.cmd` / `./mvnw`)
- **Postman** (optionnel, collection fournie : `recense-pro.postman_collection.json`)

---

## Installation et Configuration

1. **Cloner / ouvrir le projet**
   ```bash
   cd recense-pro
   ```

2. **Créer la base de données MySQL**
   Exécuter le script [`database/init.sql`](database/init.sql) dans phpMyAdmin ou MySQL CLI :
   ```sql
   CREATE DATABASE IF NOT EXISTS recense_pro_db
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_unicode_ci;
   ```

3. **Configurer les identifiants MySQL**
   Vérifier `src/main/resources/application.properties` :
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/recense_pro_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=
   ```
   *(Adaptez `spring.datasource.password` si votre serveur MySQL possède un mot de passe root.)*

4. **Charger un jeu de données initial (optionnel)**
   Après le premier démarrage (création automatique des tables par Hibernate), exécuter [`database/seed.sql`](database/seed.sql) pour insérer 12 citoyens répartis sur 8 régions du Cameroun.

---

## Lancement de l'application

Sous Windows PowerShell (avec JDK 17) :
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\mvnw.cmd spring-boot:run
```

L'API démarre sur `http://localhost:8080`.

---

## Documentation Swagger / OpenAPI

Une fois l'application démarrée :
- **Interface Swagger UI :** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Spécification OpenAPI JSON :** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- **Fichier exporté dans le dépôt :** [`openapi.json`](openapi.json)

---

## Tests automatisés et Couverture JaCoCo

Les tests utilisent une base **H2 en mémoire** configurée dans `src/test/resources/application.properties` (aucune base MySQL requise pour exécuter les tests) :

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\mvnw.cmd test
```

Le rapport de couverture **JaCoCo** est généré dans :
`target/site/jacoco/index.html`

---

## Endpoints principaux

| Méthode | URL | Description | Succès |
| :--- | :--- | :--- | :---: |
| `POST` | `/api/v1/persons` | Recenser une personne | `201` |
| `GET` | `/api/v1/persons` | Lister toutes les personnes | `200` |
| `GET` | `/api/v1/persons/{id}` | Détail d'une personne par ID | `200` |
| `GET` | `/api/v1/persons/cni/{numeroCni}` | Rechercher par numéro de CNI | `200` |
| `GET` | `/api/v1/persons/search?nom=...` | Rechercher par nom | `200` |
| `GET` | `/api/v1/persons/region/{region}` | Lister les personnes d'une région | `200` |
| `GET` | `/api/v1/persons/region/{region}/count` | Compter les personnes d'une région | `200` |
| `GET` | `/api/v1/persons/localisation/{id}` | Lister les personnes d'une localisation | `200` |
| `PUT` | `/api/v1/persons/{id}` | Mettre à jour une personne | `200` |
| `DELETE` | `/api/v1/persons/{id}` | Supprimer une personne | `204` |
| `POST` | `/api/v1/localisations` | Créer une localisation | `201` |
| `GET` | `/api/v1/localisations` | Lister toutes les localisations | `200` |
| `GET` | `/api/v1/localisations/{id}` | Détail d'une localisation | `200` |
| `GET` | `/api/v1/localisations/region/{region}` | Localisations d'une région | `200` |
| `PUT` | `/api/v1/localisations/{id}` | Modifier une localisation | `200` |
| `DELETE` | `/api/v1/localisations/{id}` | Supprimer une localisation (si vide) | `204` |

---

## Exemples de requêtes (`curl`)

### Recenser une personne
```bash
curl -X POST "http://localhost:8080/api/v1/persons" \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCni": "112233445",
    "nom": "Mballa",
    "prenom": "Jean Pierre",
    "dateNaissance": "1998-04-12",
    "sexe": "MASCULIN",
    "telephone": "677112233",
    "profession": "Enseignant",
    "situationMatrimoniale": "MARIE",
    "nombreEnfants": 2,
    "localisation": {
      "region": "Sud",
      "departement": "Mvila",
      "arrondissement": "Ebolowa 1er",
      "quartier": "Nko'\''ovos"
    }
  }'
```

### Lister les personnes d'une région
```bash
curl -X GET "http://localhost:8080/api/v1/persons/region/Sud"
```

### Compter les recensés d'une région
```bash
curl -X GET "http://localhost:8080/api/v1/persons/region/Sud/count"
```

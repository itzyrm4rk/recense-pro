package cm.recensepro;

import cm.recensepro.repository.LocalisationRepository;
import cm.recensepro.repository.PersonRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RecenseProIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private LocalisationRepository localisationRepository;

    @BeforeEach
    void cleanDb() {
        personRepository.deleteAll();
        localisationRepository.deleteAll();
    }

    @Test
    void scenariosEtape8_ShouldAllPassEndToEnd() throws Exception {
        String person1Json = """
                {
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
                    "quartier": "Nko'ovos"
                  }
                }
                """;

        // 8.1 Recenser 1re personne -> 201 Created, nom en majuscules, age calculé
        MvcResult res1 = mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(person1Json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("MBALLA"))
                .andExpect(jsonPath("$.age").isNumber())
                .andReturn();

        JsonNode p1Node = objectMapper.readTree(res1.getResponse().getContentAsString());
        long p1Id = p1Node.get("id").asLong();
        long loc1Id = p1Node.get("localisation").get("id").asLong();

        // Scénario 1 : Recenser 2e personne dans la même localisation -> même localisation.id
        String person2Json = """
                {
                  "numeroCni": "112233446",
                  "nom": "Eyenga",
                  "prenom": "Marie Claire",
                  "dateNaissance": "1994-08-23",
                  "sexe": "FEMININ",
                  "telephone": "677223344",
                  "profession": "Infirmière",
                  "situationMatrimoniale": "CELIBATAIRE",
                  "nombreEnfants": 1,
                  "localisation": {
                    "region": "Sud",
                    "departement": "Mvila",
                    "arrondissement": "Ebolowa 1er",
                    "quartier": "Nko'ovos"
                  }
                }
                """;

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(person2Json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.localisation.id").value(loc1Id));

        // Scénario 2 : Renvoyer la requête 8.1 -> 409 Conflict
        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(person1Json))
                .andExpect(status().isConflict());

        // Scénario 3 : Envoyer telephone="22233" et nom="" -> 400 avec errors.telephone et errors.nom
        String invalidValidationJson = """
                {
                  "numeroCni": "998877665",
                  "nom": "",
                  "prenom": "Paul",
                  "dateNaissance": "1990-01-10",
                  "sexe": "MASCULIN",
                  "telephone": "22233",
                  "localisation": {
                    "region": "Centre",
                    "departement": "Mfoundi",
                    "arrondissement": "Yaoundé 1er",
                    "quartier": "Bastos"
                  }
                }
                """;

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidValidationJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.telephone").exists())
                .andExpect(jsonPath("$.errors.nom").exists());

        // Scénario 4 : Envoyer sexe="HOMME" -> 400 corps de requête illisible
        String invalidEnumJson = """
                {
                  "numeroCni": "998877665",
                  "nom": "Atangana",
                  "prenom": "Paul",
                  "dateNaissance": "1990-01-10",
                  "sexe": "HOMME",
                  "telephone": "699112233",
                  "localisation": {
                    "region": "Centre",
                    "departement": "Mfoundi",
                    "arrondissement": "Yaoundé 1er",
                    "quartier": "Bastos"
                  }
                }
                """;

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEnumJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("illisible")));

        // Scénario 5 : GET /api/v1/persons/999 -> 404 Not Found
        mockMvc.perform(get("/api/v1/persons/999"))
                .andExpect(status().isNotFound());

        // Scénario 6 : GET /api/v1/persons/search?nom=mba -> 200 contenant MBALLA
        mockMvc.perform(get("/api/v1/persons/search").param("nom", "mba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom", hasItem("MBALLA")));

        // Scénario 7 : GET /api/v1/persons/region/sud/count -> 200 nombrePersonnes = 2
        mockMvc.perform(get("/api/v1/persons/region/sud/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombrePersonnes").value(2));

        // Scénario 8 : DELETE /api/v1/localisations/{loc1Id} -> 400 localisation encore habitée
        mockMvc.perform(delete("/api/v1/localisations/{id}", loc1Id))
                .andExpect(status().isBadRequest());

        // Scénario 9 : PUT /api/v1/persons/{p1Id} avec quartier "Angalé" -> 200 nouvelle localisation associée
        String updateJson = """
                {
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
                    "quartier": "Angalé"
                  }
                }
                """;

        mockMvc.perform(put("/api/v1/persons/{id}", p1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.localisation.quartier").value("Angalé"));

        // Scénario 10 : DELETE /api/v1/persons/{p1Id} puis GET -> 204 puis 404
        mockMvc.perform(delete("/api/v1/persons/{id}", p1Id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/persons/{id}", p1Id))
                .andExpect(status().isNotFound());
    }

    @Test
    void openApiDocs_ShouldBeGeneratedAndExported() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API Recense Pro — BUCREP"))
                .andExpect(jsonPath("$.paths['/api/v1/persons']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/localisations']").exists())
                .andReturn();

        String rawJson = result.getResponse().getContentAsString();
        ObjectMapper prettyMapper = objectMapper.copy().enable(SerializationFeature.INDENT_OUTPUT);
        Object jsonObj = prettyMapper.readValue(rawJson, Object.class);
        String prettyJson = prettyMapper.writeValueAsString(jsonObj);

        Files.writeString(Path.of("openapi.json"), prettyJson);
        assertThat(Files.exists(Path.of("openapi.json"))).isTrue();
    }
}

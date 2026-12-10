package cm.recensepro.controller;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.service.PersonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PersonService personService;

    private PersonRequestDto validRequest;
    private PersonResponseDto validResponse;

    @BeforeEach
    void setUp() {
        LocalisationRequestDto locReq = new LocalisationRequestDto(
                "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos");
        LocalisationResponseDto locRes = new LocalisationResponseDto(
                1L, "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos");

        validRequest = new PersonRequestDto(
                "112233445",
                "Mballa",
                "Jean Pierre",
                LocalDate.of(1998, 4, 12),
                Sexe.MASCULIN,
                "677112233",
                "Enseignant",
                SituationMatrimoniale.MARIE,
                2,
                locReq
        );

        validResponse = new PersonResponseDto(
                1L,
                "112233445",
                "MBALLA",
                "Jean Pierre",
                LocalDate.of(1998, 4, 12),
                28,
                Sexe.MASCULIN,
                "677112233",
                "Enseignant",
                SituationMatrimoniale.MARIE,
                2,
                locRes
        );
    }

    @Test
    void recenser_ShouldReturn201_WhenRequestIsValid() throws Exception {
        when(personService.recenser(any(PersonRequestDto.class))).thenReturn(validResponse);

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nom").value("MBALLA"))
                .andExpect(jsonPath("$.localisation.region").value("Sud"));
    }

    @Test
    void recenser_ShouldReturn400_WhenValidationFails() throws Exception {
        validRequest.setTelephone("22233");
        validRequest.setNom("");

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.telephone").exists())
                .andExpect(jsonPath("$.errors.nom").exists());
    }

    @Test
    void getById_ShouldReturn404_WhenPersonNotFound() throws Exception {
        when(personService.getById(999L))
                .thenThrow(new ResourceNotFoundException("Personne introuvable avec l'id 999"));

        mockMvc.perform(get("/api/v1/persons/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Personne introuvable avec l'id 999"));
    }

    @Test
    void recenser_ShouldReturn409_WhenCniAlreadyExists() throws Exception {
        when(personService.recenser(any(PersonRequestDto.class)))
                .thenThrow(new DuplicateResourceException("La personne avec la CNI 112233445 est déjà recensée"));

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}

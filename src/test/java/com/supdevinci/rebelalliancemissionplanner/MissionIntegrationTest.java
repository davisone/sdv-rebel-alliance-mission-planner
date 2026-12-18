package com.supdevinci.rebelalliancemissionplanner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

// Toute l'appli démarre : vrai service, vrai stockage. Aucun mock.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
class MissionIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void lister_renvoieLesMissionsEnJson() throws Exception {
        // Given : une vraie mission créée par l'API
        mockMvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "Sauver Leia", "planeteId": 4, "vaisseauId": 10, "equipageIds": [14]}
                                """))
                .andExpect(status().isCreated());

        // When / Then
        mockMvc.perform(get("/api/missions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missions.length()").value(1))
                .andExpect(jsonPath("$.missions[0].nom").value("Sauver Leia"));
    }
}

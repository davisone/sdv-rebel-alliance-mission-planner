package com.supdevinci.rebelalliancemissionplanner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

// Toute la chaîne : vrai contrôleur, vrai service, vrai stockage en mémoire.
// @DirtiesContext jette le contexte après la classe : les missions créées ici ne gênent pas les autres tests.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
class MissionScenarioTest {

    private static final String MISSION_FALCON = """
            {"nom": "%s", "planeteId": 4, "vaisseauId": 10, "equipageIds": [14, 13]}
            """;

    @Autowired
    MockMvc mvc;

    @Test
    void terminerUneMission_libereLeVaisseauPourUneNouvelleMission() throws Exception {
        // Consulter le catalogue
        mvc.perform(get("/api/vaisseaux"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vaisseaux[0].nom").value("Millennium Falcon"));

        // Créer une mission sur le Falcon
        String adresse = mvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MISSION_FALCON.formatted("Évacuer Hoth")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");

        // Le Falcon est engagé : une seconde mission est refusée
        mvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MISSION_FALCON.formatted("Secourir Leia")))
                .andExpect(status().isConflict());

        // Terminer la mission
        mvc.perform(post(adresse + "/terminer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINEE"));

        // La terminer une seconde fois est refusé
        mvc.perform(post(adresse + "/terminer"))
                .andExpect(status().isConflict());

        // Le Falcon est libre : il est réengagé sur une nouvelle mission
        mvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MISSION_FALCON.formatted("Secourir Leia")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vaisseau").value("Millennium Falcon"))
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"));
    }
}

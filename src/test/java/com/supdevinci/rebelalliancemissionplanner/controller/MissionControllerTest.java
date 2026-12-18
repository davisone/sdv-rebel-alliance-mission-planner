package com.supdevinci.rebelalliancemissionplanner.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.StatutMission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Tranche web : seuls le contrôleur, ErreursApi et Jackson sont chargés.
// Le service est un mock : on programme ses réponses, on ne teste que l'URL, le JSON et le code HTTP.
@WebMvcTest(MissionController.class)
class MissionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MissionService service;

    private final Vaisseau falcon = new Vaisseau(10, "Millennium Falcon", 6);
    private final Mission mission = new Mission(UUID.randomUUID(), "Sauver Leia", new Planete(4, "Hoth"), falcon,
            List.of(new Personnage(14, "Han Solo")), StatutMission.PLANIFIEE);

    @Test
    void lister_renvoieLesMissionsEnJson() throws Exception {
        when(service.lister()).thenReturn(List.of(mission));

        mockMvc.perform(get("/api/missions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missions.length()").value(1))
                .andExpect(jsonPath("$.missions[0].nom").value("Sauver Leia"))
                .andExpect(jsonPath("$.missions[0].vaisseau").value("Millennium Falcon"));
    }

    @Test
    void detail_missionInconnue_renvoie404() throws Exception {
        UUID inconnu = UUID.randomUUID();
        when(service.trouver(inconnu)).thenThrow(new ElementIntrouvableException("Mission", inconnu));

        mockMvc.perform(get("/api/missions/" + inconnu))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Mission " + inconnu + " introuvable"));
    }

    @Test
    void creer_missionValide_renvoie201EtLocation() throws Exception {
        when(service.creer(anyString(), anyInt(), anyInt(), anyList())).thenReturn(mission);

        mockMvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "Sauver Leia", "planeteId": 4, "vaisseauId": 10, "equipageIds": [14]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/missions/" + mission.id()))
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"));
    }

    @Test
    void creer_vaisseauDejaEngage_renvoie409() throws Exception {
        when(service.creer(anyString(), anyInt(), anyInt(), anyList()))
                .thenThrow(new VaisseauDejaEngageException(falcon, mission));

        mockMvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "Seconde mission", "planeteId": 4, "vaisseauId": 10, "equipageIds": [14]}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void creer_equipageTropNombreux_renvoie422() throws Exception {
        // Given : le service refuse l'équipage (R2)
        when(service.creer(anyString(), anyInt(), anyInt(), anyList()))
                .thenThrow(new EquipageTropNombreuxException(falcon, 8));

        // When / Then : ErreursApi traduit le refus en 422
        mockMvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "Trop de monde", "planeteId": 4, "vaisseauId": 10, "equipageIds": [1, 2, 3, 4, 5, 9, 10, 11]}
                                """))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void creer_nomVide_renvoie400SansAppelerLeService() throws Exception {
        mockMvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "", "planeteId": 4, "vaisseauId": 10, "equipageIds": [14]}
                                """))
                .andExpect(status().isBadRequest());

        // @Valid a bloqué la requête avant le service
        verifyNoInteractions(service);
    }
}

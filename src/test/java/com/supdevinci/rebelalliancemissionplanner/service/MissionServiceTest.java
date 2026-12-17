package com.supdevinci.rebelalliancemissionplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.LimiteMissionsAtteinteException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.StatutMission;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MissionServiceTest {

    private static final int HOTH = 4;
    private static final int MILLENNIUM_FALCON = 10;
    private static final int LIMITE_MISSIONS_EN_COURS = 4;

    private PersonnageRepository personnageRepository;
    private MissionService missionService;

    @BeforeEach
    void setUp() {
        // Objets créés à la main, sans Spring : chaque test repart d'un stockage de missions vide
        personnageRepository = new PersonnageRepositoryInMemory();
        missionService = new MissionService(new PlaneteRepositoryInMemory(), new VaisseauRepositoryInMemory(),
                personnageRepository, new MissionRepositoryInMemory(), LIMITE_MISSIONS_EN_COURS);
    }

    @Test
    void creer_missionValide_estRetrouveeParSonIdEtListee() {
        // Given
        List<Integer> hanEtChewbacca = List.of(14, 13);

        // When
        Mission mission = missionService.creer("Évacuer Hoth", HOTH, MILLENNIUM_FALCON, hanEtChewbacca);

        // Then
        Mission retrouvee = missionService.trouver(mission.id());
        assertEquals("Évacuer Hoth", retrouvee.nom());
        assertEquals("Hoth", retrouvee.planete().nom());
        assertEquals("Millennium Falcon", retrouvee.vaisseau().nom());
        assertEquals(List.of("Han Solo", "Chewbacca"), retrouvee.equipage().stream().map(Personnage::nom).toList());
        assertEquals(List.of(mission), missionService.lister());
    }

    @Test
    void trouver_idInconnu_leveElementIntrouvable() {
        // Given
        UUID idInconnu = UUID.randomUUID();

        // When / Then
        assertThrows(ElementIntrouvableException.class, () -> missionService.trouver(idInconnu));
    }

    @ParameterizedTest(name = "planète {0}, vaisseau {1}, personnage {2} : {3}")
    @CsvSource({
            "99, 10, 14, Planète 99 introuvable",
            "1,  99, 14, Vaisseau 99 introuvable",
            "1,  10, 99, Personnage 99 introuvable"
    })
    void creer_elementAbsentDuCatalogue_leveElementIntrouvable(int planeteId, int vaisseauId, int personnageId,
            String messageAttendu) {
        // Given
        List<Integer> equipage = List.of(personnageId);

        // When
        ElementIntrouvableException erreur = assertThrows(ElementIntrouvableException.class,
                () -> missionService.creer("Mission test", planeteId, vaisseauId, equipage));

        // Then
        assertEquals(messageAttendu, erreur.getMessage());
    }

    // Capacité + 1 (le pilote) : Millennium Falcon 6 + 1 = 7, X-wing 0 + 1 = 1
    @ParameterizedTest(name = "vaisseau {0} avec {1} personnes : acceptée")
    @CsvSource({"10, 7", "12, 1"})
    void creer_equipageDeCapacitePlusUn_estAcceptee(int vaisseauId, int tailleEquipage) {
        // Given
        List<Integer> equipage = personnageRepository.findAll().stream()
                .limit(tailleEquipage).map(Personnage::id).toList();

        // When
        Mission mission = missionService.creer("Mission test", HOTH, vaisseauId, equipage);

        // Then
        assertEquals(tailleEquipage, mission.equipage().size());
    }

    @ParameterizedTest(name = "vaisseau {0} avec {1} personnes : refusée")
    @CsvSource({"10, 8", "12, 2"})
    void creer_equipageDeCapacitePlusDeux_leveEquipageTropNombreux(int vaisseauId, int tailleEquipage) {
        // Given
        List<Integer> equipage = personnageRepository.findAll().stream()
                .limit(tailleEquipage).map(Personnage::id).toList();

        // When / Then
        assertThrows(EquipageTropNombreuxException.class,
                () -> missionService.creer("Mission test", HOTH, vaisseauId, equipage));
        assertEquals(List.of(), missionService.lister());
    }

    @Test
    void creer_vaisseauDejaEngage_leveVaisseauDejaEngage() {
        // Given
        Mission premiere = missionService.creer("Évacuer Hoth", HOTH, MILLENNIUM_FALCON, List.of(14));

        // When
        VaisseauDejaEngageException erreur = assertThrows(VaisseauDejaEngageException.class,
                () -> missionService.creer("Secourir Leia", 2, MILLENNIUM_FALCON, List.of(13)));

        // Then
        assertEquals("Le vaisseau Millennium Falcon est déjà engagé sur la mission \"Évacuer Hoth\"", erreur.getMessage());
        assertEquals(List.of(premiere), missionService.lister());
    }

    @Test
    void terminer_missionPlanifiee_libereSonVaisseau() {
        // Given
        Mission premiere = missionService.creer("Évacuer Hoth", HOTH, MILLENNIUM_FALCON, List.of(14));

        // When
        Mission terminee = missionService.terminer(premiere.id());
        Mission seconde = missionService.creer("Secourir Leia", 2, MILLENNIUM_FALCON, List.of(13));

        // Then
        assertEquals(StatutMission.TERMINEE, terminee.statut());
        assertEquals(StatutMission.PLANIFIEE, seconde.statut());
    }

    @Test
    void terminer_missionDejaTerminee_leveMissionDejaTerminee() {
        // Given
        Mission mission = missionService.creer("Évacuer Hoth", HOTH, MILLENNIUM_FALCON, List.of(14));
        missionService.terminer(mission.id());

        // When / Then
        assertThrows(MissionDejaTermineeException.class, () -> missionService.terminer(mission.id()));
    }

    @Test
    void creer_limiteDeMissionsEnCoursAtteinte_leveLimiteMissionsAtteinte() {
        // Given : 4 missions en cours, une par vaisseau du catalogue
        missionService.creer("Mission 1", HOTH, MILLENNIUM_FALCON, List.of(14));
        missionService.creer("Mission 2", HOTH, 12, List.of(1));
        missionService.creer("Mission 3", HOTH, 17, List.of(5));
        missionService.creer("Mission 4", HOTH, 9, List.of(13));

        // When
        LimiteMissionsAtteinteException erreur = assertThrows(LimiteMissionsAtteinteException.class,
                () -> missionService.creer("Mission 5", HOTH, MILLENNIUM_FALCON, List.of(14)));

        // Then : l'appelant connaît le nombre de missions autorisé, et rien n'a été enregistré
        assertEquals(LIMITE_MISSIONS_EN_COURS, erreur.getLimite());
        assertEquals(LIMITE_MISSIONS_EN_COURS, missionService.lister().size());
    }

    @Test
    void creer_apresAvoirTermineUneMission_redevientPossible() {
        // Given : la limite est atteinte, puis une mission se termine
        Mission premiere = missionService.creer("Mission 1", HOTH, MILLENNIUM_FALCON, List.of(14));
        missionService.creer("Mission 2", HOTH, 12, List.of(1));
        missionService.creer("Mission 3", HOTH, 17, List.of(5));
        missionService.creer("Mission 4", HOTH, 9, List.of(13));
        missionService.terminer(premiere.id());

        // When : une mission terminée ne compte plus dans la limite (et libère le Falcon)
        Mission nouvelle = missionService.creer("Mission 5", HOTH, MILLENNIUM_FALCON, List.of(14));

        // Then
        assertEquals(nouvelle, missionService.trouver(nouvelle.id()));
    }
}

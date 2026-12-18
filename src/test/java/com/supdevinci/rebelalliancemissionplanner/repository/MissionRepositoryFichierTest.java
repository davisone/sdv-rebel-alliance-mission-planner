package com.supdevinci.rebelalliancemissionplanner.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.StatutMission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tools.jackson.databind.json.JsonMapper;

// @TempDir : JUnit crée un dossier vide pour chaque test et le supprime après, le vrai fichier n'est jamais touché
class MissionRepositoryFichierTest {

    @TempDir
    Path dossierTemporaire;

    private final JsonMapper mapper = JsonMapper.builder().build();

    private final Mission mission = new Mission(UUID.randomUUID(), "Sauver Leia", new Planete(4, "Hoth"),
            new Vaisseau(10, "Millennium Falcon", 6), List.of(new Personnage(14, "Han Solo")),
            StatutMission.PLANIFIEE);

    @Test
    void fichierAbsent_demarreVideEtCreeLeFichierALaPremiereEcriture() {
        // Given : un chemin dont le dossier n'existe pas encore
        Path fichier = dossierTemporaire.resolve("data/missions.json");
        MissionRepositoryFichier repository = new MissionRepositoryFichier(fichier, mapper);
        assertTrue(repository.findAll().isEmpty());

        // When
        repository.save(mission);

        // Then
        assertTrue(Files.exists(fichier));
    }

    @Test
    void redemarrage_lesMissionsSontRelues() {
        // Given : une mission enregistrée par une première instance
        Path fichier = dossierTemporaire.resolve("missions.json");
        new MissionRepositoryFichier(fichier, mapper).save(mission);

        // When : une nouvelle instance, comme après un redémarrage
        MissionRepositoryFichier apresRedemarrage = new MissionRepositoryFichier(fichier, mapper);

        // Then
        assertEquals(List.of(mission), apresRedemarrage.findAll());
    }

    @Test
    void redemarrage_unVaisseauEngageLeResteApres() {
        // Given : le Falcon engagé sur une mission, puis un redémarrage
        Path fichier = dossierTemporaire.resolve("missions.json");
        new MissionRepositoryFichier(fichier, mapper).save(mission);
        MissionService serviceApresRedemarrage = new MissionService(new PlaneteRepositoryInMemory(),
                new VaisseauRepositoryInMemory(), new PersonnageRepositoryInMemory(),
                new MissionRepositoryFichier(fichier, mapper), 4);

        // When / Then : R3 refuse une seconde mission sur le Falcon
        assertThrows(VaisseauDejaEngageException.class,
                () -> serviceApresRedemarrage.creer("Seconde mission", 4, 10, List.of(13)));
    }
}

package com.supdevinci.rebelalliancemissionplanner.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import tools.jackson.databind.json.JsonMapper;

// Choisi quand alliance.missions.stockage = fichier.
// Pas de copie en mémoire : chaque méthode lit le fichier JSON, et save le réécrit en entier.
@Repository
// Spring crée cette classe seulement si alliance.missions.stockage a la bonne valeur dans application.yml
@ConditionalOnProperty(name = "alliance.missions.stockage", havingValue = "fichier")
public class MissionRepositoryFichier implements MissionRepository {

    // Le contenu du fichier : {"missions": [ ... ]}
    record FichierMissions(List<Mission> missions) {
    }

    private final Path fichier;
    private final JsonMapper mapper;

    public MissionRepositoryFichier(@Value("${alliance.missions.fichier}") Path fichier, JsonMapper mapper) {
        this.fichier = fichier;
        this.mapper = mapper;
    }

    @Override
    public Mission save(Mission mission) {
        List<Mission> missions = new ArrayList<>(lire());
        // Une mission déjà connue est remplacée
        missions.removeIf(m -> m.id().equals(mission.id()));
        missions.add(mission);
        ecrire(missions);
        return mission;
    }

    @Override
    public Optional<Mission> findById(UUID id) {
        return lire().stream()
                .filter(mission -> mission.id().equals(id))
                .findFirst();
    }

    @Override
    public List<Mission> findAll() {
        return lire();
    }

    private List<Mission> lire() {
        // Fichier absent au premier lancement : aucune mission
        if (!Files.exists(fichier)) {
            return List.of();
        }
        return mapper.readValue(fichier.toFile(), FichierMissions.class).missions();
    }

    private void ecrire(List<Mission> missions) {
        try {
            Path dossier = fichier.toAbsolutePath().getParent();
            Files.createDirectories(dossier);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(fichier.toFile(), new FichierMissions(missions));
    }
}

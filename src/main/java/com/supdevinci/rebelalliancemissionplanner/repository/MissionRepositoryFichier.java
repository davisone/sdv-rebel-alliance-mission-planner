package com.supdevinci.rebelalliancemissionplanner.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import tools.jackson.databind.json.JsonMapper;

// Choisi quand alliance.missions.stockage = fichier.
// Le fichier est lu une fois au démarrage, puis la copie en mémoire est réécrite en entier à chaque save.
@Repository
// Spring crée cette classe seulement si alliance.missions.stockage a la bonne valeur dans application.yml
@ConditionalOnProperty(name = "alliance.missions.stockage", havingValue = "fichier")
public class MissionRepositoryFichier implements MissionRepository {

    // Le contenu du fichier : {"missions": [ ... ]}
    record FichierMissions(List<Mission> missions) {
    }

    private final Map<UUID, Mission> missions = new LinkedHashMap<>();
    private final Path fichier;
    private final JsonMapper mapper;

    public MissionRepositoryFichier(@Value("${alliance.missions.fichier}") Path fichier, JsonMapper mapper) {
        this.fichier = fichier;
        this.mapper = mapper;
        // Fichier absent au premier lancement : on part d'une liste vide
        if (Files.exists(fichier)) {
            mapper.readValue(fichier.toFile(), FichierMissions.class).missions()
                    .forEach(mission -> missions.put(mission.id(), mission));
        }
    }

    @Override
    public Mission save(Mission mission) {
        missions.put(mission.id(), mission);
        ecrire();
        return mission;
    }

    @Override
    public Optional<Mission> findById(UUID id) {
        return Optional.ofNullable(missions.get(id));
    }

    @Override
    public List<Mission> findAll() {
        return List.copyOf(missions.values());
    }

    private void ecrire() {
        try {
            Path dossier = fichier.toAbsolutePath().getParent();
            Files.createDirectories(dossier);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(fichier.toFile(), new FichierMissions(List.copyOf(missions.values())));
    }
}

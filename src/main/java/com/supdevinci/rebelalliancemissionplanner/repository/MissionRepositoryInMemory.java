package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

// Stockage par défaut : choisi quand alliance.missions.stockage = memoire, ou si la propriété est absente
@Repository
// Spring crée cette classe seulement si alliance.missions.stockage a la bonne valeur dans application.yml
@ConditionalOnProperty(name = "alliance.missions.stockage", havingValue = "memoire", matchIfMissing = true)
public class MissionRepositoryInMemory implements MissionRepository {

    // LinkedHashMap garde l'ordre d'insertion : la liste sort dans l'ordre de création
    private final Map<UUID, Mission> missions = new LinkedHashMap<>();

    @Override
    public Mission save(Mission mission) {
        missions.put(mission.id(), mission);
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
}

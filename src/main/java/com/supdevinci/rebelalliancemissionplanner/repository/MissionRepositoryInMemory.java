package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import org.springframework.stereotype.Repository;

@Repository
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

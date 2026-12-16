package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

// Au jour 3, une implémentation fichier remplacera celle en mémoire sans toucher au service
public interface MissionRepository {

    Mission save(Mission mission);

    Optional<Mission> findById(UUID id);

    List<Mission> findAll();
}

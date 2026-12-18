package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

// Deux implémentations (mémoire, fichier) : application.yml choisit, le service ne change pas
public interface MissionRepository {

    Mission save(Mission mission);

    Optional<Mission> findById(UUID id);

    List<Mission> findAll();
}

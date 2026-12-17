package com.supdevinci.rebelalliancemissionplanner.controller.dto;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.StatutMission;

// Aplatie : on renvoie les noms, pas les objets du modèle
public record MissionResponse(UUID id, String nom, String planete, String vaisseau, List<String> equipage,
        StatutMission statut) {

    public static MissionResponse from(Mission mission) {
        return new MissionResponse(
                mission.id(),
                mission.nom(),
                mission.planete().nom(),
                mission.vaisseau().nom(),
                mission.equipage().stream().map(Personnage::nom).toList(),
                mission.statut());
    }
}

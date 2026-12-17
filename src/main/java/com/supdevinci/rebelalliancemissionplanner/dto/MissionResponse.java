package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

public record MissionResponse(UUID id, String nom, String planete, String vaisseau, List<String> equipage) {

    public static MissionResponse depuis(Mission mission) {
        return new MissionResponse(
                mission.id(),
                mission.nom(),
                mission.planete().nom(),
                mission.vaisseau().nom(),
                mission.equipage().stream().map(Personnage::nom).toList());
    }
}

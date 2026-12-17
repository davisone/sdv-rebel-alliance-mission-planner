package com.supdevinci.rebelalliancemissionplanner.controller.dto;

import java.util.List;

// JSON reçu pour créer une mission. int : un id absent est refusé par Jackson (400)
public record MissionRequest(String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {
}

package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;

public record CreerMissionRequest(String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {
}

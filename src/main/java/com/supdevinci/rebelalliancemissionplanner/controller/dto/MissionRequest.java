package com.supdevinci.rebelalliancemissionplanner.controller.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// JSON reçu pour créer une mission. Champ vide ou id absent : 400 avant d'atteindre le service
public record MissionRequest(@NotBlank String nom, int planeteId, int vaisseauId,
        @NotEmpty List<@NotNull Integer> equipageIds) {
}

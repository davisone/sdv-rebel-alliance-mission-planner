package com.supdevinci.rebelalliancemissionplanner.controller;

import java.net.URI;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.controller.dto.ListeMissionsResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.MissionRequest;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.MissionResponse;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/missions")
public class MissionController {

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    // @Valid contrôle le JSON reçu (400 sinon). Les règles R1 à R3 restent dans le service.
    @PostMapping
    public ResponseEntity<MissionResponse> creer(@Valid @RequestBody MissionRequest requete) {
        Mission creee = missionService.creer(
                requete.nom(), requete.planeteId(), requete.vaisseauId(), requete.equipageIds());
        URI adresse = URI.create("/api/missions/" + creee.id());
        // 201 Created + en-tête Location : l'adresse de la nouvelle mission
        return ResponseEntity.created(adresse).body(MissionResponse.from(creee));
    }

    @GetMapping("/{id}")
    public MissionResponse detail(@PathVariable UUID id) {
        return MissionResponse.from(missionService.trouver(id));
    }

    // R5 : terminer est une action (POST), pas une modification libre du statut par le client
    @PostMapping("/{id}/terminer")
    public MissionResponse terminer(@PathVariable UUID id) {
        return MissionResponse.from(missionService.terminer(id));
    }

    @GetMapping
    public ListeMissionsResponse lister() {
        return new ListeMissionsResponse(missionService.lister().stream().map(MissionResponse::from).toList());
    }
}

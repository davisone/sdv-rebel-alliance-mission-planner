package com.supdevinci.rebelalliancemissionplanner.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionRequest;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionResponse;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/missions")
public class MissionController {

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping
    public List<MissionResponse> lister() {
        return missionService.lister().stream()
                .map(MissionResponse::depuis)
                .toList();
    }

    @GetMapping("/{id}")
    public MissionResponse consulter(@PathVariable UUID id) {
        return MissionResponse.depuis(missionService.trouver(id));
    }

    @PostMapping
    public ResponseEntity<MissionResponse> creer(@RequestBody CreerMissionRequest requete) {
        Mission mission = missionService.creer(
                requete.nom(),
                requete.planeteId(),
                requete.vaisseauId(),
                requete.equipageIds());
        URI adresse = URI.create("/missions/" + mission.id());
        return ResponseEntity.created(adresse).body(MissionResponse.depuis(mission));
    }
}

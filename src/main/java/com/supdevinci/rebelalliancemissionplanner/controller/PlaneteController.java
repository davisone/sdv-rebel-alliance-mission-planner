package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.controller.dto.ListePlanetesResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.PlaneteResponse;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/planetes")
public class PlaneteController {

    private final CatalogueService catalogueService;

    public PlaneteController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping
    public ListePlanetesResponse lister() {
        return new ListePlanetesResponse(
                catalogueService.listerPlanetes().stream().map(PlaneteResponse::from).toList());
    }
}

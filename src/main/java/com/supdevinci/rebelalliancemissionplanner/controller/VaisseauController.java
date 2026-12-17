package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.controller.dto.ListeVaisseauxResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.VaisseauResponse;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Couche fine : traduit HTTP vers le service, aucune règle métier ici
@RestController
@RequestMapping("/api/vaisseaux")
public class VaisseauController {

    private final CatalogueService catalogueService;

    public VaisseauController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping
    public ListeVaisseauxResponse lister() {
        return new ListeVaisseauxResponse(
                catalogueService.listerVaisseaux().stream().map(VaisseauResponse::from).toList());
    }
}

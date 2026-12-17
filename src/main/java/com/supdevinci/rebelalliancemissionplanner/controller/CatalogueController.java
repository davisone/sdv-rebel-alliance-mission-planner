package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.controller.dto.ListePersonnagesResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.ListePlanetesResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.ListeVaisseauxResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.PersonnageResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.PlaneteResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.VaisseauResponse;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Couche fine : traduit HTTP vers le service, aucune règle métier ici
@RestController
@RequestMapping("/api")
public class CatalogueController {

    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/vaisseaux")
    public ListeVaisseauxResponse vaisseaux() {
        return new ListeVaisseauxResponse(
                catalogueService.listerVaisseaux().stream().map(VaisseauResponse::from).toList());
    }

    @GetMapping("/planetes")
    public ListePlanetesResponse planetes() {
        return new ListePlanetesResponse(
                catalogueService.listerPlanetes().stream().map(PlaneteResponse::from).toList());
    }

    @GetMapping("/personnages")
    public ListePersonnagesResponse personnages() {
        return new ListePersonnagesResponse(
                catalogueService.listerPersonnages().stream().map(PersonnageResponse::from).toList());
    }

    @GetMapping("/vaisseaux/{id}")
    public VaisseauResponse vaisseau(@PathVariable int id) {
        return VaisseauResponse.from(catalogueService.trouverVaisseau(id));
    }

    @GetMapping("/planetes/{id}")
    public PlaneteResponse planete(@PathVariable int id) {
        return PlaneteResponse.from(catalogueService.trouverPlanete(id));
    }

    @GetMapping("/personnages/{id}")
    public PersonnageResponse personnage(@PathVariable int id) {
        return PersonnageResponse.from(catalogueService.trouverPersonnage(id));
    }
}

package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.controller.dto.ListePersonnagesResponse;
import com.supdevinci.rebelalliancemissionplanner.controller.dto.PersonnageResponse;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personnages")
public class PersonnageController {

    private final CatalogueService catalogueService;

    public PersonnageController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping
    public ListePersonnagesResponse lister() {
        return new ListePersonnagesResponse(
                catalogueService.listerPersonnages().stream().map(PersonnageResponse::from).toList());
    }
}

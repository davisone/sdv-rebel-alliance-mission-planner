package com.supdevinci.rebelalliancemissionplanner.controller;

import java.util.List;

import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// @RestController : chaque méthode renvoie du JSON. Aucune règle métier ici.
@RestController
@RequestMapping("/vaisseaux")
public class VaisseauController {

    private final VaisseauRepository vaisseauRepository;

    public VaisseauController(VaisseauRepository vaisseauRepository) {
        this.vaisseauRepository = vaisseauRepository;
    }

    // GET /vaisseaux : Spring transforme la liste en tableau JSON
    @GetMapping
    public List<VaisseauResponse> lister() {
        return vaisseauRepository.findAll().stream().map(VaisseauResponse::from).toList();
    }
}

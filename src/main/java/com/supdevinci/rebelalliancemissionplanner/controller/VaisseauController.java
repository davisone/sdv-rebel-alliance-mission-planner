package com.supdevinci.rebelalliancemissionplanner.controller;

import java.util.List;

import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauResponse;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vaisseaux")
public class VaisseauController {

    private final VaisseauRepository vaisseauRepository;

    public VaisseauController(VaisseauRepository vaisseauRepository) {
        this.vaisseauRepository = vaisseauRepository;
    }

    @GetMapping
    public List<VaisseauResponse> lister() {
        return vaisseauRepository.findAll().stream()
                .map(VaisseauResponse::depuis)
                .toList();
    }

    @GetMapping("/{id}")
    public VaisseauResponse consulter(@PathVariable int id) {
        return vaisseauRepository.findById(id)
                .map(VaisseauResponse::depuis)
                .orElseThrow(() -> new ElementIntrouvableException("Vaisseau", id));
    }
}

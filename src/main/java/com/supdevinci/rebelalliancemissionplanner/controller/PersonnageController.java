package com.supdevinci.rebelalliancemissionplanner.controller;

import java.util.List;

import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageResponse;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/personnages")
public class PersonnageController {

    private final PersonnageRepository personnageRepository;

    public PersonnageController(PersonnageRepository personnageRepository) {
        this.personnageRepository = personnageRepository;
    }

    @GetMapping
    public List<PersonnageResponse> lister() {
        return personnageRepository.findAll().stream()
                .map(PersonnageResponse::depuis)
                .toList();
    }

    @GetMapping("/{id}")
    public PersonnageResponse consulter(@PathVariable int id) {
        return personnageRepository.findById(id)
                .map(PersonnageResponse::depuis)
                .orElseThrow(() -> new ElementIntrouvableException("Personnage", id));
    }
}

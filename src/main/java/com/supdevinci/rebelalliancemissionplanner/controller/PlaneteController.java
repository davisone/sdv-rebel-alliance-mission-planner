package com.supdevinci.rebelalliancemissionplanner.controller;

import java.util.List;

import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/planetes")
public class PlaneteController {

    private final PlaneteRepository planeteRepository;

    public PlaneteController(PlaneteRepository planeteRepository) {
        this.planeteRepository = planeteRepository;
    }

    @GetMapping
    public List<PlaneteResponse> lister() {
        return planeteRepository.findAll().stream().map(PlaneteResponse::from).toList();
    }
}

package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;

public record PlaneteResponse(int id, String nom) {

    static PlaneteResponse from(Planete planete) {
        return new PlaneteResponse(planete.id(), planete.nom());
    }
}

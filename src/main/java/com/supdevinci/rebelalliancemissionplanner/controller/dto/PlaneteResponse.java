package com.supdevinci.rebelalliancemissionplanner.controller.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;

public record PlaneteResponse(int id, String nom) {

    public static PlaneteResponse from(Planete planete) {
        return new PlaneteResponse(planete.id(), planete.nom());
    }
}

package com.supdevinci.rebelalliancemissionplanner.controller.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

public record PersonnageResponse(int id, String nom) {

    public static PersonnageResponse from(Personnage personnage) {
        return new PersonnageResponse(personnage.id(), personnage.nom());
    }
}

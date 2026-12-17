package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

public record PersonnageResponse(int id, String nom) {

    static PersonnageResponse from(Personnage personnage) {
        return new PersonnageResponse(personnage.id(), personnage.nom());
    }
}

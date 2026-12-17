package com.supdevinci.rebelalliancemissionplanner.controller.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

// Objet renvoyé en JSON : on n'expose pas le modèle métier tel quel
public record VaisseauResponse(int id, String nom, int capacitePassagers) {

    public static VaisseauResponse from(Vaisseau vaisseau) {
        return new VaisseauResponse(vaisseau.id(), vaisseau.nom(), vaisseau.capacitePassagers());
    }
}

package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;
import java.util.UUID;

public record Mission(UUID id, String nom, Planete planete, Vaisseau vaisseau, List<Personnage> equipage,
        StatutMission statut) {

    // Un record est immuable : on ne change pas son statut, on renvoie une copie avec le nouveau statut
    public Mission avecStatut(StatutMission nouveauStatut) {
        return new Mission(id, nom, planete, vaisseau, equipage, nouveauStatut);
    }
}

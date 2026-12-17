package com.supdevinci.rebelalliancemissionplanner.controller.dto;

import java.util.List;

// Enveloppe plutôt que tableau nu : on pourra ajouter un total sans casser les clients
public record ListeVaisseauxResponse(List<VaisseauResponse> vaisseaux) {
}

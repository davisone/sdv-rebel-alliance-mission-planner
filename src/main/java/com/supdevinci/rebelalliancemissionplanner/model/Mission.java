package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;
import java.util.UUID;

public record Mission(UUID id, String nom, Planete planete, Vaisseau vaisseau, List<Personnage> equipage) {
}

package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public class EquipageTropNombreuxException extends MissionException {

    public EquipageTropNombreuxException(Vaisseau vaisseau, int tailleEquipage) {
        super("Équipage de " + tailleEquipage + " personnes trop nombreux pour le vaisseau " + vaisseau.nom()
                + " : " + (vaisseau.capacitePassagers() + 1) + " au maximum (1 pilote + "
                + vaisseau.capacitePassagers() + " passagers)");
    }
}

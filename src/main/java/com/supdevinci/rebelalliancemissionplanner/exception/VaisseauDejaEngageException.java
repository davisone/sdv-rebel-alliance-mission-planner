package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public class VaisseauDejaEngageException extends MissionException {

    public VaisseauDejaEngageException(Vaisseau vaisseau, Mission missionExistante) {
        super("Le vaisseau " + vaisseau.nom() + " est déjà engagé sur la mission \"" + missionExistante.nom() + "\"");
    }
}

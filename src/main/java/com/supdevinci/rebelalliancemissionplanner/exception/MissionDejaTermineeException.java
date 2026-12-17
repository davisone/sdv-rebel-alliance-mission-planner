package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

public class MissionDejaTermineeException extends MissionException {

    public MissionDejaTermineeException(Mission mission) {
        super("La mission \"" + mission.nom() + "\" est déjà terminée");
    }
}

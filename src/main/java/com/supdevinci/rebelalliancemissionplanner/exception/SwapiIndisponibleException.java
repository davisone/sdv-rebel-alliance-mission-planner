package com.supdevinci.rebelalliancemissionplanner.exception;

// Le message ne contient pas l'URL de SWAPI, la cause d'origine reste dans l'exception pour les logs.
public class SwapiIndisponibleException extends MissionException {

    public SwapiIndisponibleException(Throwable cause) {
        super("Le catalogue des vaisseaux est indisponible", cause);
    }
}

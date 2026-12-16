package com.supdevinci.rebelalliancemissionplanner.exception;

public class ElementIntrouvableException extends MissionException {

    public ElementIntrouvableException(String type, Object id) {
        super(type + " " + id + " introuvable");
    }
}

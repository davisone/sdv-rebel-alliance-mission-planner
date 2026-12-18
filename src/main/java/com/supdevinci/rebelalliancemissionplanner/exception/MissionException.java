package com.supdevinci.rebelalliancemissionplanner.exception;

// Ancêtre commun de toutes les erreurs métier de l'application
public abstract class MissionException extends RuntimeException {

    protected MissionException(String message) {
        super(message);
    }
    protected MissionException(String message, Throwable cause) {super(message, cause);}}
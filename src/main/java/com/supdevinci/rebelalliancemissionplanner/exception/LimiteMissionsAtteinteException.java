package com.supdevinci.rebelalliancemissionplanner.exception;

// R6 : l'Alliance ne peut pas mener plus de missions non terminées que la limite
public class LimiteMissionsAtteinteException extends MissionException {

    private final int limite;

    public LimiteMissionsAtteinteException(int limite) {
        super("Limite atteinte : l'Alliance ne peut mener que " + limite
                + " missions en cours à la fois. Terminez une mission avant d'en créer une nouvelle");
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }
}

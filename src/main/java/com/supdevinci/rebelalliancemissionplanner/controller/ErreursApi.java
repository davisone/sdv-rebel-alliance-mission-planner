package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.LimiteMissionsAtteinteException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.SwapiIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// Un seul endroit traduit les exceptions en codes HTTP, pour tous les contrôleurs.
// ResponseEntityExceptionHandler garde les réponses de Spring (400, 404, 405...) :
// sans lui, le filet Exception plus bas les transformerait en 500.
@RestControllerAdvice
public class ErreursApi extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ErreursApi.class);

    @ExceptionHandler(ElementIntrouvableException.class)
    public ProblemDetail introuvable(ElementIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 422 : requête bien formée, refusée par une règle métier (R2)
    @ExceptionHandler(EquipageTropNombreuxException.class)
    public ProblemDetail equipageTropNombreux(EquipageTropNombreuxException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    // 409 : le vaisseau existe, mais son état (déjà engagé) empêche la mission (R3)
    @ExceptionHandler(VaisseauDejaEngageException.class)
    public ProblemDetail vaisseauDejaEngage(VaisseauDejaEngageException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    // 409 : la mission existe, mais son état (déjà terminée) empêche de la terminer à nouveau (R5)
    @ExceptionHandler(MissionDejaTermineeException.class)
    public ProblemDetail missionDejaTerminee(MissionDejaTermineeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    // 409 : l'Alliance a déjà atteint son nombre de missions en cours (R6).
    // La limite est aussi renvoyée dans un champ à part, lisible par un programme
    @ExceptionHandler(LimiteMissionsAtteinteException.class)
    public ProblemDetail limiteMissionsAtteinte(LimiteMissionsAtteinteException e) {
        LOG.warn("Création refusée : limite de {} missions en cours atteinte", e.getLimite());
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        probleme.setProperty("limite", e.getLimite());
        return probleme;
    }

    // 503 : SWAPI ne répond pas. La cause (avec l'URL) va dans les logs, jamais au client
    @ExceptionHandler(SwapiIndisponibleException.class)
    public ProblemDetail swapiIndisponible(SwapiIndisponibleException e) {
        LOG.warn("SWAPI indisponible", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    // Filet de sécurité : le détail et la cause dans les logs, un message neutre au client
    @ExceptionHandler(Exception.class)
    public ProblemDetail inattendue(Exception e) {
        LOG.error("Erreur inattendue", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur");
    }
}

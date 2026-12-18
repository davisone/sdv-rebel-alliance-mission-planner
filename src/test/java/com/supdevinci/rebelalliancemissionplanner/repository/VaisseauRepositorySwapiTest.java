package com.supdevinci.rebelalliancemissionplanner.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Optional;

import com.supdevinci.rebelalliancemissionplanner.exception.SwapiIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositorySwapi.VaisseauSwapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.client.RestClient;

// Tests sans Spring et sans réseau : SWAPI n'est jamais appelé
class VaisseauRepositorySwapiTest {

    // localhost:1 : aucun serveur n'y écoute, la connexion est refusée tout de suite
    private final VaisseauRepositorySwapi repository = new VaisseauRepositorySwapi(
            RestClient.builder(), "http://localhost:1", Duration.ofSeconds(1), Duration.ofSeconds(1));

    @ParameterizedTest
    @CsvSource({
            "6, 6",
            "'843,342', 843342"
    })
    void versModele_convertitLaCapacite(String passengersSwapi, int capaciteAttendue) {
        // Given : un vaisseau tel que SWAPI le renvoie
        VaisseauSwapi swapi = new VaisseauSwapi("Millennium Falcon", passengersSwapi, "https://swapi.dev/api/starships/10/");

        // When
        Optional<Vaisseau> vaisseau = repository.versModele(swapi);

        // Then
        assertEquals(Optional.of(new Vaisseau(10, "Millennium Falcon", capaciteAttendue)), vaisseau);
    }

    @ParameterizedTest
    @ValueSource(strings = {"n/a", "unknown"})
    void versModele_capaciteInconnue_exclutLeVaisseau(String passengersSwapi) {
        // Given
        VaisseauSwapi swapi = new VaisseauSwapi("Star Destroyer", passengersSwapi, "https://swapi.dev/api/starships/3/");

        // When / Then
        assertTrue(repository.versModele(swapi).isEmpty());
    }

    @Test
    void swapiInjoignable_leveSwapiIndisponibleAvecLaCause() {
        // When
        SwapiIndisponibleException erreur = assertThrows(SwapiIndisponibleException.class, repository::findAll);

        // Then : la cause technique est gardée pour les logs
        assertNotNull(erreur.getCause());
    }
}

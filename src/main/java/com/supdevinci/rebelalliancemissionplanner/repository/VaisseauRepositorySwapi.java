package com.supdevinci.rebelalliancemissionplanner.repository;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import com.supdevinci.rebelalliancemissionplanner.exception.SwapiIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// Choisi quand alliance.vaisseaux.source = swapi.
// Seule classe qui connaît le format de SWAPI : le reste de l'application ne voit que des Vaisseau.
@Repository
@ConditionalOnProperty(name = "alliance.vaisseaux.source", havingValue = "swapi")
public class VaisseauRepositorySwapi implements VaisseauRepository {

    private static final Logger LOG = LoggerFactory.getLogger(VaisseauRepositorySwapi.class);

    // La réponse de SWAPI, limitée aux champs utiles : {"results": [{"name": ..., "passengers": ..., "url": ...}]}
    record PageSwapi(List<VaisseauSwapi> results) {
    }

    record VaisseauSwapi(String name, String passengers, String url) {
    }

    private final RestClient client;

    public VaisseauRepositorySwapi(RestClient.Builder builder,
                                   @Value("${alliance.swapi.url}") String url,
                                   @Value("${alliance.swapi.delai-connexion}") Duration delaiConnexion,
                                   @Value("${alliance.swapi.delai-lecture}") Duration delaiLecture) {
        // Sans délais, un SWAPI muet bloquerait la requête indéfiniment
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(delaiConnexion);
        factory.setReadTimeout(delaiLecture);
        this.client = builder.baseUrl(url).requestFactory(factory).build();
    }

    // Une requête : la première page de SWAPI suffit
    @Override
    public List<Vaisseau> findAll() {
        try {
            PageSwapi page = client.get().uri("/starships/").retrieve().body(PageSwapi.class);
            return page.results().stream().map(this::versModele).flatMap(Optional::stream).toList();
        } catch (RestClientException e) {
            throw new SwapiIndisponibleException(e);
        }
    }

    @Override
    public Optional<Vaisseau> findById(int id) {
        return findAll().stream().filter(v -> v.id() == id).findFirst();
    }

    // Seul endroit qui décide quoi faire des données SWAPI.
    // L'id est le dernier morceau de l'URL (.../starships/10/), "843,342" devient 843342,
    // et un vaisseau à la capacité inconnue ("n/a", "unknown") est exclu du catalogue.
    private Optional<Vaisseau> versModele(VaisseauSwapi swapi) {
        String[] morceaux = swapi.url().split("/");
        int id = Integer.parseInt(morceaux[morceaux.length - 1]);
        try {
            int capacite = Integer.parseInt(swapi.passengers().replace(",", ""));
            return Optional.of(new Vaisseau(id, swapi.name(), capacite));
        } catch (NumberFormatException e) {
            LOG.info("Vaisseau {} exclu : capacité inconnue ({})", id, swapi.passengers());
            return Optional.empty();
        }
    }
}

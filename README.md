# Rebel Alliance Mission Planner

TP du module M1 (SUP DE VINCI) : planifier les missions de l'Alliance rebelle, avec une API REST, un stockage fichier et les vaisseaux de SWAPI.

Binôme : Evan Davison et Iliès Djerbi.

## Technologies

- Java 25
- Spring Boot 4.2
- Maven (wrapper fourni)

## Lancer

Depuis IntelliJ IDEA (classe `RebelAllianceMissionPlannerApplication`), ou en ligne de commande, avec Java 25 :

```bash
mvn spring-boot:run      # macOS / Linux, Maven installé
mvnw.cmd spring-boot:run # Windows, avec le wrapper fourni
```

L'application écoute sur http://localhost:8080. Par défaut, les missions sont enregistrées dans `data/missions.json` et les vaisseaux viennent de SWAPI (voir plus bas pour changer).

## Tests

```bash
mvn clean test           # ou mvnw.cmd clean test sous Windows
```

Les tests n'ont pas besoin du réseau : leur configuration (`src/test/resources/application.properties`) garde les missions en mémoire et les vaisseaux en dur.

| Classe | Ce qu'elle teste |
|---|---|
| `MissionServiceTest` | les règles R1 à R6, sans Spring |
| `MissionControllerTest` | les routes et les codes HTTP, avec un service simulé (`@WebMvcTest`) |
| `MissionIntegrationTest`, `MissionScenarioTest` | l'application complète (`@SpringBootTest`) |
| `MissionRepositoryFichierTest` | le stockage fichier, dans un dossier temporaire |
| `VaisseauRepositorySwapiTest` | la conversion des données SWAPI et le cas SWAPI injoignable, sans réseau |

## Catalogue

Le starter fournit le **catalogue écrit en dur**, réparti selon les couches vues en cours :

| Type (`model`) | Contrat (`repository`) | Implémentation en dur (`repository`) |
|---|---|---|
| `Vaisseau` (id, nom, capacité de passagers) | `VaisseauRepository` | `VaisseauRepositoryInMemory` |
| `Planete` (id, nom) | `PlaneteRepository` | `PlaneteRepositoryInMemory` |
| `Personnage` (id, nom) | `PersonnageRepository` | `PersonnageRepositoryInMemory` |

Les identifiants sont ceux de [SWAPI](https://swapi.dev). Les implémentations sont des beans Spring (`@Repository`) : il suffit de demander le contrat dans un constructeur.

Au jour 3, les vaisseaux peuvent venir de SWAPI à la place (section « Vaisseaux depuis SWAPI »).

## API REST (jour 2)

Une fois l'application lancée, la documentation générée est sur http://localhost:8080/swagger-ui.html (chaque route s'y teste avec « Try it out »).

| Verbe | URL | Réponse |
|---|---|---|
| `GET` | `/api/vaisseaux` | 200, `{"vaisseaux": [...]}` |
| `GET` | `/api/vaisseaux/{id}` | 200, un vaisseau |
| `GET` | `/api/planetes` | 200, `{"planetes": [...]}` |
| `GET` | `/api/planetes/{id}` | 200, une planète |
| `GET` | `/api/personnages` | 200, `{"personnages": [...]}` |
| `GET` | `/api/personnages/{id}` | 200, un personnage |
| `POST` | `/api/missions` | 201, la mission créée, son adresse dans l'en-tête `Location` |
| `GET` | `/api/missions` | 200, `{"missions": [...]}` |
| `GET` | `/api/missions/{id}` | 200, la mission avec les noms de la planète, du vaisseau et de l'équipage |
| `POST` | `/api/missions/{id}/terminer` | 200, la mission terminée ; 409 si elle l'est déjà (R5) |

Exemple de création :

```bash
curl -i -X POST http://localhost:8080/api/missions \
  -H "Content-Type: application/json" \
  -d '{"nom": "Évacuer Hoth", "planeteId": 4, "vaisseauId": 10, "equipageIds": [14, 13]}'
```

```
HTTP/1.1 201
Location: /api/missions/c29d9548-7260-4e74-a9e7-94042c67f770

{"id":"c29d9548-...","nom":"Évacuer Hoth","planete":"Hoth","vaisseau":"Millennium Falcon","equipage":["Han Solo","Chewbacca"],"statut":"PLANIFIEE"}
```

Toutes les requêtes sont dans `api.http`, à exécuter depuis IntelliJ.

### Erreurs

Un seul gestionnaire (`ErreursApi`, `@RestControllerAdvice`) traduit les exceptions en codes HTTP. Le corps suit le format standard `ProblemDetail` :

```
{"detail":"Planète 99 introuvable","status":404,"title":"Not Found"}
```

| Cas | Code |
|---|---|
| Corps invalide : nom vide, équipage vide, id absent, JSON illisible | 400 |
| Planète, vaisseau, personnage ou mission inconnus | 404 |
| Vaisseau déjà engagé sur une mission non terminée (R3), mission déjà terminée (R5) | 409 |
| Déjà 4 missions en cours (R6) : la limite est aussi dans le champ `limite` de la réponse | 409 |
| Équipage trop nombreux pour le vaisseau (R2) | 422 |
| Erreur inattendue : message neutre au client, détail et trace dans les logs | 500 |
| SWAPI injoignable ou trop lent : l'URL de SWAPI n'est pas donnée au client | 503 |

## Stockage des missions (jour 3)

Le stockage se choisit dans `application.yml`, sans recompiler :

```yaml
alliance:
  missions:
    stockage: fichier              # ou memoire (valeur par défaut si absente)
    fichier: data/missions.json
```

Chaque valeur peut aussi venir d'une variable d'environnement, par exemple `ALLIANCE_MISSIONS_STOCKAGE=memoire`.

| Valeur | Implémentation de `MissionRepository` |
|---|---|
| `memoire` | `MissionRepositoryInMemory` : les missions disparaissent au redémarrage |
| `fichier` | `MissionRepositoryFichier` : les missions sont relues au démarrage |

Le fichier n'est pas versionné (`data/` est dans `.gitignore`). S'il n'existe pas, l'application démarre avec une liste vide et le crée, avec son dossier, à la première mission.

### Format du fichier

Un objet avec une seule clé `missions`, qui contient les missions complètes, telles que le modèle `Mission` :

```json
{
  "missions" : [ {
    "id" : "f2302b43-9f91-4ea7-a1ef-e1bad9453d33",
    "nom" : "Sauver Leia",
    "planete" : { "id" : 4, "nom" : "Hoth" },
    "vaisseau" : { "id" : 10, "nom" : "Millennium Falcon", "capacitePassagers" : 6 },
    "equipage" : [ { "id" : 14, "nom" : "Han Solo" } ],
    "statut" : "PLANIFIEE"
  } ]
}
```

## Vaisseaux depuis SWAPI (jour 3)

La source des vaisseaux se choisit dans `application.yml`, sans recompiler. Les planètes et les personnages restent en dur.

```yaml
alliance:
  vaisseaux:
    source: swapi                  # ou en-dur (valeur par défaut si absente)
  swapi:
    url: https://swapi.dev/api     # ou l'adresse d'un clone local de SWAPI
    delai-connexion: 2s
    delai-lecture: 3s
```

| Valeur | Implémentation de `VaisseauRepository` |
|---|---|
| `swapi` | `VaisseauRepositorySwapi` : la première page de `/starships/`, lue à chaque appel |
| `en-dur` | `VaisseauRepositoryInMemory` : les 4 vaisseaux du starter |

Si SWAPI ne répond pas dans les délais, l'API renvoie `503`. Les tests utilisent toujours les vaisseaux en dur et n'appellent jamais SWAPI.

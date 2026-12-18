# Rebel Alliance Mission Planner · Starter

Point de départ du TP du module M1. L'énoncé est fourni à part (TP jour 1, 2 et 3).

## Technologies

- Java 25
- Spring Boot 4.2
- Maven (wrapper fourni)

## Lancer

Depuis IntelliJ IDEA (classe `RebelAllianceMissionPlannerApplication`), ou en ligne de commande :

```bash
mvnw.cmd spring-boot:run
mvnw.cmd clean test
```

## Ce que le starter fournit

Le **catalogue écrit en dur** du jour 1, réparti selon les couches vues en cours :

| Type (`model`) | Contrat (`repository`) | Implémentation en dur (`repository`) |
|---|---|---|
| `Vaisseau` (id, nom, capacité de passagers) | `VaisseauRepository` | `VaisseauRepositoryInMemory` |
| `Planete` (id, nom) | `PlaneteRepository` | `PlaneteRepositoryInMemory` |
| `Personnage` (id, nom) | `PersonnageRepository` | `PersonnageRepositoryInMemory` |

Les identifiants sont ceux de [SWAPI](https://swapi.dev). Les implémentations sont des beans Spring (`@Repository`) : il suffit de demander le contrat dans un constructeur.

> Les noms des classes, des attributs, des méthodes et des packages **ne sont pas imposés** : renommez, déplacez, complétez librement.

Tout le reste (missions, règles métier, API, persistance, client SWAPI) est à écrire.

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

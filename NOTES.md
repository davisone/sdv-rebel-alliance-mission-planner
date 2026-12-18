# Notes de conception

## 1. Où vit chaque règle ?

R1 et R2 ne concernent que la mission en cours de création : R1 consulte le catalogue, R2 compare la taille de l'équipage à la capacité du vaisseau.
R2 pourrait donc vivre dans le record `Mission` lui-même, vérifiée dans son constructeur, puisqu'elle n'a besoin de rien d'autre que la mission.
R3, elle, dépend de toutes les missions déjà créées : seul un objet qui a accès au stockage peut la vérifier, c'est-à-dire le service.
Pour garder le code simple et lisible, les trois règles sont regroupées dans `MissionService.creer`, dans l'ordre R1, R2, R3.

## 2. Qui génère l'identifiant d'une mission, et pourquoi à cet endroit ?

Le service, au moment de la création, avec un `UUID`.
Une mission a ainsi un identifiant dès qu'elle existe, et cet identifiant ne dépend pas du stockage : au jour 3, le stockage en mémoire sera remplacé par un fichier sans toucher à la génération des ids.
Un UUID est unique sans avoir besoin de connaître les missions déjà enregistrées, contrairement à un compteur.

## 3. La liste des missions : tableau JSON nu ou objet qui la contient ? (jour 2)

Un objet qui la contient : `GET /api/missions` renvoie `{"missions": [...]}`, et non `[...]`.
Avec un tableau nu, ajouter un total ou une pagination obligerait à changer la racine du JSON, de tableau en objet : tous les clients existants casseraient.
Avec l'enveloppe, il suffit d'ajouter un champ à côté de la liste, par exemple `{"total": 42, "page": 1, "missions": [...]}`. Ajouter un champ reste compatible, les anciens clients l'ignorent.
Le même choix est appliqué aux listes du catalogue, pour que toute l'API se lise de la même façon.

## 4. Terminer une mission (R5, jour 2)

Une mission créée est `PLANIFIEE` ; l'action `POST /api/missions/{id}/terminer` la passe à `TERMINEE`. La terminer une seconde fois lève `MissionDejaTermineeException` (409).
Le statut est un enum `StatutMission` plutôt qu'un `String` : une faute de frappe ne compile pas, et le cycle de vie complet (bonus) n'aura qu'à ajouter des valeurs.
`Mission` est un record, donc immuable : terminer crée une copie avec le nouveau statut (`avecStatut`), que `save` enregistre à la place de l'ancienne puisque l'id est le même.

**Règle modifiée :** R3 devient « un vaisseau ne peut pas être engagé sur deux missions **non terminées** ». Une mission terminée libère son vaisseau.

## 5. Limiter le nombre de missions (R6, jour 2)

L'Alliance ne mène pas plus de 4 missions **non terminées** à la fois : une mission terminée libère sa place, comme elle libère son vaisseau (R5).
Au-delà, `LimiteMissionsAtteinteException` est traduite en **409** : la demande est correcte, mais elle entre en conflit avec l'état actuel des missions, comme R3.
L'appelant est averti du nombre autorisé dans le message, et dans un champ `limite` du `ProblemDetail`, lisible par un programme sans analyser le texte.

La limite n'est pas écrite en dur : elle vient de `application.yml` (`alliance.missions.limite-en-cours`), lue avec `@Value`, et se surcharge sans recompiler avec la variable d'environnement `ALLIANCE_MISSIONS_LIMITE_EN_COURS`.
R6 est vérifiée **avant** R3 : la limite vaut pour toute l'Alliance, quel que soit le vaisseau demandé. C'est d'ailleurs nécessaire avec le catalogue actuel, qui ne compte que 4 vaisseaux : sans cet ordre, une 5e mission serait toujours refusée par R3 et R6 ne se déclencherait jamais.

**Test modifié :** le constructeur de `MissionService` reçoit la limite ; `MissionServiceTest` la passe à la main (4), sans autre changement des tests d'hier.

## 6. Pourquoi 409 pour un vaisseau déjà engagé, et 422 pour un équipage trop nombreux ?

Le 422 signale une demande refusée pour elle-même : un équipage de 8 dans le Falcon sera toujours refusé, quel que soit le moment où on la fait.
Le 409 signale une demande correcte en soi, mais en conflit avec l'état actuel : la même mission sur le Falcon sera acceptée dès que la mission qui l'occupe sera terminée.
Pour la même raison, une mission déjà terminée (R5) et la limite de missions en cours (R6) répondent 409 : la limite se libère quand une mission se termine.

## 7. Pourquoi une action « terminer » plutôt qu'une modification du statut par le client ?

Avec un `PUT` ou un `PATCH` sur le statut, le client pourrait écrire n'importe quel statut, par exemple repasser une mission terminée en planifiée et réengager un vaisseau déjà pris.
Avec l'action `POST /api/missions/{id}/terminer`, c'est le service qui décide si la transition est permise et qui la fait. La règle reste à un seul endroit, côté serveur.
Ajouter les autres transitions du bonus (démarrer, annuler, échouer) se fera de la même façon, une action par transition.

## 8. Les tests `@SpringBootTest` partagent le même contexte : comment c'est géré ?

Le scénario complet (catalogue, création, terminer, réengager le vaisseau) est un seul test de `MissionScenarioTest`, dans l'ordre : les étapes s'enchaînent dans la même méthode.
La classe porte `@DirtiesContext` : Spring jette son contexte après elle, donc les missions qu'elle crée ne sont pas visibles par les autres tests.
Les règles elles-mêmes sont testées sans Spring dans `MissionServiceTest`, où chaque test repart d'un stockage vide (`@BeforeEach`).

## 9. Le stockage fichier relit-il le fichier à chaque opération ? (jour 3)

Non. `MissionRepositoryFichier` lit le fichier une seule fois, au démarrage, et garde une copie en mémoire. Les lectures (`findById`, `findAll`) se font sur cette copie ; chaque `save` met la copie à jour puis réécrit tout le fichier.
Limites :
- Deux instances en même temps : chacune a sa copie et réécrit tout le fichier, donc la dernière qui écrit efface les missions de l'autre.
- Arrêt brutal pendant l'écriture : le fichier peut rester à moitié écrit, et l'application ne redémarre plus. On l'éviterait en écrivant dans un fichier temporaire puis en le renommant.

## 10. Le modèle sérialisé directement, ou un objet dédié au fichier ? (jour 3)

Le modèle directement : le fichier contient des `Mission` complètes (le vaisseau, la planète et l'équipage y sont recopiés), dans un petit record `FichierMissions` qui forme la clé `missions`. C'est le plus simple.
La contrepartie : le format du fichier dépend du modèle. Si on renomme un champ de `Mission` (par exemple `nom` en `titre`), les anciens fichiers contiennent encore `nom` : le mapper de Spring ignore ce champ inconnu et `titre` reste à `null`. La donnée est perdue sans erreur visible.
Un objet dédié, avec seulement des identifiants (`vaisseauId`, `planeteId`, `equipageIds`), séparerait le fichier du modèle et éviterait de recopier le catalogue, au prix d'une relecture qui va chercher chaque élément dans le catalogue.

## 11. Ce qui pose problème dans les données de SWAPI (jour 3)

- Pas de champ `id` : l'identifiant est caché dans l'URL (`https://swapi.dev/api/starships/10/`). On prend le dernier morceau.
- Les nombres sont des textes, parfois avec un séparateur de milliers : `"843,342"` pour l'Étoile de la mort. On retire les virgules avant de convertir.
- La capacité peut être inconnue : `"n/a"` (Star Destroyer) ou `"unknown"`. Décision : le vaisseau est **exclu** du catalogue, avec une ligne de log. Inventer une capacité (0 ou autre) fausserait la règle R2.
- Les noms des champs sont en anglais (`name`, `passengers`) et la liste est dans une page (`results`, `next`) : seule la première page est lue.

Ces trois décisions sont prises à un seul endroit : la méthode `versModele` de `VaisseauRepositorySwapi`.

## 12. Où est la conversion SWAPI vers le modèle ? (jour 3)

Dans `VaisseauRepositorySwapi`, la seule classe qui connaît SWAPI. Elle a ses propres objets pour la réponse (`PageSwapi`, `VaisseauSwapi`, tout en texte) et les convertit en `Vaisseau`, notre modèle. Le service et les contrôleurs ne voient que des `Vaisseau` et n'ont pas changé.
Une panne de SWAPI devient `SwapiIndisponibleException` (503), qui garde la cause pour les logs mais ne donne pas l'URL au client. Elle reste distincte de `ElementIntrouvableException` (404).
Si demain les vaisseaux venaient d'un fichier local, on écrirait une troisième implémentation de `VaisseauRepository` et une nouvelle valeur pour `alliance.vaisseaux.source`. Rien d'autre ne bougerait.
Limite connue : chaque appel interroge SWAPI, donc créer une mission envoie une requête (`findById` relit la page). Un cache gardé quelques minutes l'éviterait.

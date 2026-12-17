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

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

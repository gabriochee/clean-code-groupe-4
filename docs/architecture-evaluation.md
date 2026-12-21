# Architecture de l'évaluation

## Modèle métier

Une fiche (`Card`) associe un module, une `Metric`, un `Threshold` et un `Level`. Chaque `Metric` connaît son propre sens de comparaison (`Comparison.AT_LEAST` ou `Comparison.AT_MOST`). Les règles de comparaison ne sont donc pas dispersées dans l'application : ajouter une métrique revient à ajouter une valeur dans l'enum `Metric`.

`Level` décrit la progression d'une fiche, du niveau 1 au niveau 6, puis `STABILIZED`. Il porte les transitions (`promote`, `demote`) et l'intervalle de révision de chaque niveau. Une fiche stabilisée ne change plus de niveau.

## Évaluation d'une mesure

`EvaluationPolicy` est un service de domaine, sans dépendance à Spring ni au format HTTP. Il compare une mesure au seuil de la fiche et produit une `Evaluation` immuable : mesure, seuil, sens de comparaison, taux d'écart et `Conformity`.

- Une mesure conforme a un taux d'écart de 0 et la conformité `CONFORM`.
- Une mesure non conforme a un taux d'écart de `|mesure − seuil| / seuil`.
- Un écart jusqu'à 20 % inclus est `MINOR_DEVIATION`, au-delà `MAJOR_DEVIATION`.
- Une mesure négative est refusée avec `InvalidInputException`.

La limite de 20 % est vérifiée en comparant l'écart à `seuil × 0,2`, sans passer par le taux déjà arrondi. La frontière exacte n'est ainsi jamais faussée par un arrondi.

L'évaluation ne modifie pas la fiche : elle permet la pré-évaluation affichée avant la revue définitive.

## Progression de niveau

`LevelProgressionPolicy` calcule le niveau suivant à partir du niveau actuel et de la conformité effective :

| Conformité effective | Niveau suivant |
| --- | --- |
| `CONFORM` | niveau supérieur (le niveau 6 devient `STABILIZED`) |
| `MINOR_DEVIATION` | niveau inférieur, sans passer sous le niveau 1 |
| `MAJOR_DEVIATION` | retour au niveau 1 |

Elle reçoit la conformité effective plutôt que l'évaluation. Une dérogation pourra ainsi forcer `CONFORM` sans modifier l'évaluation mesurée, qui reste consultable.

## Résultat d'une revue

`ReviewOutcome` regroupe la fiche mise à jour, l'évaluation mesurée, le niveau précédent et l'indicateur de dérogation (`waived`), comme dans le contrat d'API.

## Métriques

Le cas d'utilisation `GetMetrics` liste les métriques disponibles. Il est assemblé par `EvaluationConfiguration` et exposé par `MetricController` sur `GET /metrics`, à travers le DTO `MetricResponse`. Le contrôleur ne contient aucune règle métier.

## Front-end

Le dossier `features/evaluation` sépare :

- les types issus du Swagger (`types.ts`) ;
- les appels HTTP typés (`api.ts`), qui passent par le client partagé ;
- l'affichage du résultat (`EvaluationResult`) ;
- le formulaire de revue (`CardReviewForm`), qui gère la saisie, la pré-évaluation, la dérogation et les erreurs.

Le front n'applique aucune règle métier : il affiche la conformité et le taux d'écart renvoyés par le serveur.

## Tests

Les tests couvrent :

- les deux sens de comparaison et l'égalité au seuil ;
- la limite exacte de 20 % et son dépassement ;
- la progression de chaque niveau, le niveau minimal et la stabilisation ;
- le refus d'une mesure négative ;
- le contrat JSON de `GET /metrics` ;
- les appels HTTP et le comportement du formulaire côté front.

# Architecture des sessions de révision

## Modèle métier

`ReviewSession` représente une session de révision, qui est identifiée par sa date, puisque l'application ne gère actuellement qu'un seul utilisateur. Les fiches sont référencées par leur identifiant afin d'éviter une dépendance directe entre les deux agrégats. Une session est immuable et unique. Lorsqu'une fiche est évaluée, une nouvelle instance de session est créée. Une fiche ne peut pas être évaluée si elle n'a pas été proposée ou si elle a déjà été évaluée. Les fiches restantes sont calculées à partir des fiches proposées et évaluées pour éviter de stocker deux fois la même information (DRY).

## Stockage

L'interface `ReviewSessionRepository` permet de séparer stockage et logique métier. Son implémentation actuelle stocke les sessions en mémoire en les classant par date. Elle permet de retrouver la session précédente et empêche la création de deux sessions pour une même journée. Cela gère aussi le cas des demandes simultanées. Le stockage pourra être remplacé par une base de données sans modifier la logique métier.

## Gestion du temps

Nous utilisons `Clock` pour la date du jour. L'injection de cette dépendance permet de fixer une date pendant les tests et de rendre leurs résultats reproductibles.

## Notifications

L'interface `NotificationPort` prévoit l'ajout futur de rappels quotidiens à une heure choisie.

## Tests

Les tests couvrent :

- la création des sessions
- l'évaluation des fiches
- le refus des évaluations invalides et le stockage des sessions.

Tout ce qui concerne la configuration Spring est testé séparément.

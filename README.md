# Revue espacée — Groupe 4

Application de suivi et de révision espacée de métriques
de qualité du code.

## Technologies

- Backend : Java 21, Spring Boot, Maven
- Frontend : React, TypeScript, Vite, Tailwind CSS
- Tests : JUnit, Mockito, Vitest, React Testing Library

## Prérequis

- Java 21
- Node.js 26 et npm
- Git

## Lancement du backend

```bash
cd backend
./mvnw spring-boot:run
```

L'API est disponible sur http://localhost:8080.

## Lancement du frontend

Dans un second terminal, depuis la racine du projet :

```bash
cd frontend
npm ci
npm run dev
```

L'application est accessible sur http://localhost:5173.

## Tests

### Backend

```bash
cd backend
./mvnw clean test
```

### Frontend

```bash
cd frontend
npm run test
```

### Couverture des tests frontend

```bash
cd frontend
npm run coverage
```

## Architecture

Le backend suit une architecture hexagonale :

- `domain` : modèles et règles métier.
- `application` : cas d'utilisation.
- `infrastructure` : API REST, stockage et configuration Spring.

La logique métier est indépendante de Spring et du stockage.
Les dépendances sont injectées pour faciliter les tests et
le remplacement des implémentations.

## Documentation

- [Sujet](docs/Sujet.pdf)
- [Contrat API Swagger](docs/Swagger.yaml)
- [Architecture des sessions](docs/architecture-sessions.md)
- [Architecture des évaluations](docs/architecture-evaluation.md)

## Stockage

Les données sont stockées en mémoire. Elles sont donc
perdues au redémarrage du backend.

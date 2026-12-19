# Application de Gestion de Projets Agile

Spring Boot 3.3 / Java 17 / MySQL / Spring Security (JWT).

## Lancer
1. `DROP DATABASE IF EXISTS agile_db;` (le schema a change : la base se recree au demarrage)
2. Adapter `spring.datasource.password` et `app.jwt.secret` dans `src/main/resources/application.properties`
3. `mvn test` puis `mvn spring-boot:run` (API sur http://localhost:8080/api)

Les tests utilisent H2 en memoire (`src/test/resources/application.properties`).

## Documentation
`docs/Guide_technique_projet_agile.pdf` : architecture, relations, roles, patterns, endpoints, demo, questions de soutenance.

Premiere etape : `POST /api/auth/register` puis `POST /api/auth/login`, puis en-tete `Authorization: Bearer <token>`.

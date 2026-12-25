# Devoir 1 - API REST : registre de modèles de Machine Learning

API REST permettant aux data scientists de publier leurs modèles de Machine Learning, de les classer par tags et d'enregistrer les résultats de leurs évaluations.

- **Binôme :** Mouad Erraji, Abdelaziz Lahder (Master Data et IA, INPT, 2026-2027)
- **Module :** Développement d'APIs et SDLC (Prof. Driss Allaki)
- **Rapport :** [`REST_API_ERRAJI_LAHDER.pdf`](REST_API_ERRAJI_LAHDER.pdf)

## Technologies

| Rôle | Choix |
|---|---|
| Langage / framework | Java 17, Spring Boot 4.2.1 (Spring Web MVC) |
| Persistance | Spring Data JPA (Hibernate), base H2 en mémoire (`jdbc:h2:mem:registrydb`) |
| Validation | Jakarta Bean Validation (`@Valid`, `@Size`, `@Pattern`, `@AssertTrue`...) |
| Documentation | springdoc-openapi : Swagger UI sur `/docs` |
| Tests | JUnit 5 + MockMvc (13 tests), collection Postman (35 requêtes) |
| Internationalisation | `MessageSource` + `messages.properties` (anglais) / `messages_fr.properties` (français), selon `Accept-Language` |
| Build | Maven (wrapper `mvnw`) |

## Architecture

```
src/main/java/ma/inpt/registry
├── model/        entités JPA : User, Location, MlModel, Evaluation, Ids (id 24 hexa, dates)
├── dao/          repositories Spring Data : UserRepository, MlModelRepository, EvaluationRepository
├── dto/          corps de requête validés (UserCreate, ModelUpdate...) et vues JSON (Views)
├── service/      logique métier + transactions : UserService, ModelService, EvaluationService
├── controller/   contrôleurs REST : /users, /models, /tags, /evaluations
├── error/        ErrorCode, ApiException, GlobalExceptionHandler ({"error": "CODE"})
└── config/       DataSeeder (données de démo), OpenApiConfig (Swagger)
```

## Lancer le projet

Prérequis : JDK 17 (la variable `JAVA_HOME` doit pointer vers le JDK 17).

```bash
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
```

| URL | Contenu |
|---|---|
| http://localhost:8080/ | vérification rapide (`{"message": "ML Model Registry API"}`) |
| http://localhost:8080/docs | Swagger UI (les 18 opérations) |
| http://localhost:8080/h2-console | console H2 (`jdbc:h2:mem:registrydb`, utilisateur `sa`, sans mot de passe) |

Au démarrage, 3 utilisateurs et 4 modèles de démonstration sont insérés (`app.seed.enabled=true`).

## Tests

```bash
./mvnw test                   # 13 tests JUnit / MockMvc
npx newman run postman/ML_Model_Registry.postman_collection.json -e postman/Local.postman_environment.json
```

Dans Postman : importer `postman/ML_Model_Registry.postman_collection.json` et `postman/Local.postman_environment.json`, choisir l'environnement **Local**, puis exécuter les dossiers 1 à 6 dans l'ordre, puis le dossier 8 (internationalisation). Le dossier 7 (SERVER_ERROR) demande d'abord `DROP TABLE EVALUATIONS;` dans la console H2.

## Opérations

| Ressource | Verbe et chemin | Réponse |
|---|---|---|
| Utilisateurs | `GET /users?page=&limit=` | List de User Preview, tri par date d'inscription |
| | `GET /users/{id}` | User Full |
| | `POST /users` | 201 + User Full (firstName, lastName, email obligatoires) |
| | `PATCH /users/{id}` | User Full mis à jour (email interdit) |
| | `DELETE /users/{id}` | `{"id"}` ; ses modèles et évaluations sont supprimés (cascade) |
| Modèles | `GET /models` | List de Model Preview, tri par date de publication |
| | `GET /users/{id}/models` | modèles d'un utilisateur |
| | `GET /tags/{tag}/models` | modèles d'un tag |
| | `GET /models/{id}` | Model |
| | `POST /models` | 201 + Model (owner, name, framework, version obligatoires) |
| | `PATCH /models/{id}` | Model mis à jour (owner interdit) |
| | `DELETE /models/{id}` | `{"id"}` ; ses évaluations sont supprimées |
| Évaluations | `GET /evaluations` | List d'Evaluation, tri par date de création |
| | `GET /models/{id}/evaluations` | évaluations d'un modèle |
| | `GET /users/{id}/evaluations` | évaluations publiées par un utilisateur |
| | `POST /evaluations` | 201 + Evaluation (author, model, metric, value obligatoires) |
| | `DELETE /evaluations/{id}` | `{"id"}` |
| Tags | `GET /tags` | List de chaînes |

Pagination : `page` commence à 0, `limit` entre 5 et 50 (20 par défaut).

## Erreurs

Toutes les erreurs ont le même format : `{"error": "CODE", "message": "...", "detail": ...}`. `error` est un code stable ; `message` et `detail` sont traduits selon l'en-tête `Accept-Language` (anglais par défaut, français avec `Accept-Language: fr`). Les textes sont dans `src/main/resources/messages*.properties`.

```bash
curl -H "Accept-Language: fr" http://localhost:8080/users/123
# {"error":"PARAMS_NOT_VALID","message":"Le format d’un paramètre d’URL est invalide.","detail":"Identifiant « 123 » invalide : 24 caractères hexadécimaux attendus."}
```

| Code | HTTP | Cas |
|---|---|---|
| `PARAMS_NOT_VALID` | 400 | id de l'URL qui n'a pas 24 caractères hexadécimaux, `page`/`limit` invalides |
| `BODY_NOT_VALID` | 400 | JSON mal formé, clé inconnue (email/owner en modification), contrainte non respectée, référence inexistante |
| `RESOURCE_NOT_FOUND` | 404 | id valide mais absent |
| `PATH_NOT_FOUND` | 404 | chemin inconnu (405 si le chemin existe avec un autre verbe) |
| `SERVER_ERROR` | 500 | exception inattendue (journalisée côté serveur, sans détail pour le client) |

## Historique

La première version de ce dépôt était écrite en Python (FastAPI). Elle reste disponible dans l'historique git ; la version actuelle a été réécrite en Spring Boot avec le même contrat d'API.

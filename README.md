# Registre de modèles de Machine Learning

Projet universitaire : API REST permettant de publier des modèles de Machine Learning, de les classer par tags et d'enregistrer leurs évaluations. Le contrat de l'API suit le sujet **Développement d'APIs et SDLC, 2026-2027**.

## Technologies et architecture

- Python, FastAPI et Pydantic pour l'API HTTP et la validation.
- SQLAlchemy ORM et SQLite pour les données relationnelles.
- Pytest et FastAPI TestClient pour les tests automatisés.
- Postman pour les scénarios HTTP manuels.

Les routes sont séparées par ressource dans `app/routers/`. `app/models.py` définit les tables et relations, `app/schemas.py` valide les entrées, `app/serializers.py` compose les réponses publiques, `app/utils.py` fournit pagination et vérification des identifiants, et `app/errors.py` uniformise les erreurs. `app/main.py` assemble l'application et crée les tables si elles n'existent pas.

Les identifiants sont générés côté serveur sous forme de 24 caractères hexadécimaux. Les dates de publication et d'inscription sont générées côté serveur en UTC. SQLite a ses clés étrangères activées afin que les suppressions en cascade fonctionnent.

## Installation sous Windows

Dans PowerShell, depuis le dossier du projet :

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
```

Si PowerShell bloque l'activation du script, exécuter directement les programmes de l'environnement :

```powershell
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --reload
```

## Base de données et démarrage

Par défaut, SQLite utilise `registry.db` dans le dossier courant. Le démarrage de l'application crée les tables manquantes automatiquement. Pour choisir une autre base, définir `DATABASE_URL` avant de lancer Uvicorn, par exemple :

```powershell
$env:DATABASE_URL = "sqlite:///./registry.db"
python -m uvicorn app.main:app --reload
```

Pour remplir la base de démonstration :

```powershell
python seed.py
```

**Attention :** `seed.py` supprime les tables et recrée la base de démonstration. Ne l'exécutez pas si `registry.db` contient des données à conserver. Les tests, eux, utilisent une base SQLite en mémoire isolée et ne réinitialisent pas la base de développement.

L'API est disponible à `http://127.0.0.1:8000` et Swagger à `http://127.0.0.1:8000/docs`.

## Contrat et endpoints

Les routes utilisent des noms de ressources au pluriel. Les listes sont triées par date décroissante, sauf `/tags` qui renvoie les noms par ordre alphabétique. Les codes de succès sont `200` pour lecture, modification ou suppression, et `201` pour création.

| Méthode | Route | Description |
|---|---|---|
| GET | `/users` | Liste paginée d'utilisateurs en User Preview |
| GET | `/users/{user_id}` | Détail complet d'un utilisateur |
| POST | `/users` | Création d'un utilisateur |
| PATCH | `/users/{user_id}` | Modification partielle ; email interdit |
| DELETE | `/users/{user_id}` | Suppression d'un utilisateur |
| GET | `/users/{user_id}/models` | Modèles appartenant à un utilisateur |
| GET | `/models` | Liste paginée de modèles en Model Preview |
| GET | `/models/{model_id}` | Détail complet d'un modèle |
| POST | `/models` | Création d'un modèle |
| PATCH | `/models/{model_id}` | Modification partielle ; owner interdit |
| DELETE | `/models/{model_id}` | Suppression d'un modèle |
| GET | `/tags` | Liste paginée des tags |
| GET | `/tags/{tag}/models` | Modèles correspondant à un tag |
| GET | `/evaluations` | Liste paginée d'évaluations |
| GET | `/models/{model_id}/evaluations` | Évaluations d'un modèle |
| GET | `/users/{user_id}/evaluations` | Évaluations publiées par un utilisateur |
| POST | `/evaluations` | Création d'une évaluation |
| DELETE | `/evaluations/{evaluation_id}` | Suppression d'une évaluation |

### Objets et validation

Les clés inconnues sont refusées. `title` accepte `mr`, `miss`, `dr` ou la chaîne vide. Les noms d'utilisateur ont une longueur de 2 à 50 caractères, l'email doit être valide et unique, et les champs optionnels d'utilisateur respectent les formats définis dans les schémas.

Un modèle exige `name` (3-50 caractères), `framework` (`pytorch`, `tensorflow`, `sklearn`, `xgboost` ou `other`), `version` au format `x.y.z` et un `owner` existant. `description` (6-1000 caractères), `artifactUrl`, `downloads` (par défaut `0`) et `tags` (par défaut `[]`) suivent les contraintes de `ModelCreate`. Les tags sont normalisés en minuscules sans doublons.

Une évaluation exige `metric`, `value`, `author` et `model`. Les métriques permises sont `accuracy`, `f1`, `auc`, `rmse` et `mae`. Les trois premières acceptent une valeur de 0 à 1 inclus ; `rmse` et `mae` acceptent toute valeur positive ou nulle. `datasetName` (2-100 caractères) et `comment` (2-500 caractères) sont optionnels et valent `null` par défaut. `author` et `model` doivent être des identifiants au format du projet et référencer des ressources existantes. L'id et `publishDate` sont générés automatiquement.

Les réponses d'évaluation contiennent `id`, `metric`, `value`, `datasetName`, `comment`, `author` (User Preview), `model` (son identifiant) et `publishDate` au format ISO 8601 UTC.

### Pagination

Les endpoints de liste acceptent `page` (index à partir de 0, défaut `0`) et `limit` (défaut `20`, de `5` à `50`). Le total est calculé après filtrage et avant pagination ; les lignes sont récupérées par la base de données.

```json
{
  "data": [],
  "total": 0,
  "page": 0,
  "limit": 20
}
```

### Exemple de création d'une évaluation

Remplacer les valeurs d'identifiant par celles retournées par les créations d'utilisateur et de modèle :

```http
POST /evaluations
Content-Type: application/json
```

```json
{
  "metric": "accuracy",
  "value": 0.95,
  "datasetName": "Test Dataset",
  "comment": "Good performance",
  "author": "0123456789abcdef01234567",
  "model": "89abcdef0123456701234567"
}
```

Exemple de réponse `201 Created` :

```json
{
  "id": "fedcba987654321001234567",
  "metric": "accuracy",
  "value": 0.95,
  "datasetName": "Test Dataset",
  "comment": "Good performance",
  "author": {
    "id": "0123456789abcdef01234567",
    "title": "",
    "firstName": "Ahmed",
    "lastName": "Alami",
    "picture": null
  },
  "model": "89abcdef0123456701234567",
  "publishDate": "2026-12-13T16:00:00.000Z"
}
```

### Gestion des erreurs

Toutes les erreurs suivent le format `{"error": "CODE"}` ; un champ `detail` peut apporter une précision sans divulguer d'informations internes.

| Code | HTTP | Exemple |
|---|---:|---|
| `PARAMS_NOT_VALID` | 400 | Identifiant du chemin mal formé ou pagination invalide |
| `BODY_NOT_VALID` | 400 | Corps manquant/invalide, métrique ou valeur hors limites, clé interdite, auteur/modèle référencé inexistant |
| `RESOURCE_NOT_FOUND` | 404 | Identifiant bien formé mais ressource absente |
| `PATH_NOT_FOUND` | 404 | Route inexistante ; une méthode non autorisée renvoie également ce code avec HTTP 405 |
| `SERVER_ERROR` | 500 | Erreur inattendue, journalisée côté serveur sans trace exposée au client |

Les identifiants d'URL sont validés avant accès à la base. Pour la création, les références `author` et `model` se trouvent dans le corps : leur absence en base est donc signalée comme `BODY_NOT_VALID`.

### Relations, suppressions et choix REST

`GET` est sûr et idempotent ; `POST` crée une ressource et renvoie `201` ; `PATCH` ne modifie que les champs fournis ; `DELETE` est idempotent quant à l'effet, et renvoie `RESOURCE_NOT_FOUND` si la ressource a déjà disparu. Les champs email et owner ne sont pas modifiables par PATCH.

La suppression d'un utilisateur supprime ses modèles et évaluations, ainsi que les évaluations attachées à ses modèles. Ce choix évite de conserver des références dont l'User Preview obligatoire ne pourrait plus être sérialisé. La suppression d'un modèle supprime également ses évaluations. Les relations SQLAlchemy et clés étrangères SQLite appliquent ces cascades.

## Tests

Installer les dépendances, puis exécuter :

```powershell
python -m pytest -q
```

Les tests couvrent les 18 opérations, les représentations, les filtres, pagination, validations, erreurs, relations et suppressions en cascade. Le fixture remplace la connexion par une base SQLite en mémoire et supprime ses tables à la fin ; il ne touche jamais `registry.db`.

## Postman

Importer `postman/ML_Model_Registry.postman_collection.json` et `postman/Local.postman_environment.json` dans Postman, puis sélectionner l'environnement `Local`. Il définit `baseUrl` ; la collection enregistre automatiquement `userId`, `modelId`, `evaluationId` et l'identifiant du modèle de démonstration en cascade pendant les requêtes de création.

Exécuter les dossiers dans l'ordre prévu (Users, Models, Evaluations, Tags, Cascade et erreurs) afin de créer les ressources avant de les utiliser. Les requêtes d'erreur vérifient les codes HTTP et les codes applicatifs. Il n'existe pas de moyen API normal de provoquer une panne interne sans injection artificielle ; le test pytest simule une exception inattendue pour confirmer `SERVER_ERROR` et l'absence de détails internes dans la réponse.

## Structure du dépôt

```text
app/
  main.py
  database.py
  models.py
  schemas.py
  serializers.py
  errors.py
  utils.py
  routers/
    users.py
    ml_models.py
    tags.py
    evaluations.py
tests/
  conftest.py
  test_api.py
postman/
  ML_Model_Registry.postman_collection.json
  Local.postman_environment.json
seed.py
requirements.txt
```

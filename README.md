# Devoir 1 - API REST : registre de modèles ML

API faite avec **Python / FastAPI** + **SQLite** (via SQLAlchemy). Pas besoin d'installer de base de données, le fichier `registry.db` est créé automatiquement au lancement.

On a coupé le devoir en deux :

- **Partie 1 (faite)** : mise en place du projet, gestion des erreurs, pagination, **Utilisateurs**, **Modèles ML** et **Tags**.
- **Partie 2 (à faire)** : **Évaluations**, puis les tests avec Postman et le rapport PDF.

---

## Lancer le projet

```bash
python -m venv .venv
# Windows
.venv\Scripts\activate
# Linux / Mac
source .venv/bin/activate

pip install -r requirements.txt
python seed.py                    # optionnel : remet la base à zéro avec 3 users et 4 modèles
uvicorn app.main:app --reload
```

L'API tourne sur http://127.0.0.1:8000 et la doc Swagger est sur http://127.0.0.1:8000/docs (pratique pour tester vite fait sans Postman).

## Structure

```
app/
  main.py            -> crée l'app, branche les routers et les handlers d'erreur
  database.py        -> connexion SQLite + get_db()
  models.py          -> les tables (User, MLModel, ModelTag, Evaluation)
  schemas.py         -> validation des body (pydantic)
  serializers.py     -> transforme un objet de la base en JSON au format du sujet
  errors.py          -> les 5 codes d'erreur + handlers
  utils.py           -> pagination, vérification des id, get_or_404
  routers/
    users.py
    ml_models.py
    tags.py
    evaluations.py   -> PARTIE 2
seed.py              -> données de test
```

---

## Partie 1 - ce qui est fait

### Routes

| Méthode | Route | Description | Code OK |
|---|---|---|---|
| GET | `/users` | liste paginée, triée par date d'inscription | 200 |
| GET | `/users/{id}` | user complet | 200 |
| POST | `/users` | création (`firstName`, `lastName`, `email` obligatoires) | 201 |
| PATCH | `/users/{id}` | mise à jour partielle, `email` interdit | 200 |
| DELETE | `/users/{id}` | renvoie `{"id": ...}` | 200 |
| GET | `/users/{id}/models` | modèles d'un user | 200 |
| GET | `/models` | liste paginée, triée par date de publication | 200 |
| GET | `/models/{id}` | modèle complet | 200 |
| POST | `/models` | création (`owner`, `name`, `framework`, `version` obligatoires) | 201 |
| PATCH | `/models/{id}` | mise à jour partielle, `owner` interdit | 200 |
| DELETE | `/models/{id}` | renvoie `{"id": ...}` | 200 |
| GET | `/tags` | liste des tags (chaînes) | 200 |
| GET | `/tags/{tag}/models` | modèles qui ont ce tag | 200 |

Pagination sur toutes les listes : `?page=0&limit=20` (page commence à 0, limit entre 5 et 50). Les listes sont triées de la plus récente à la plus ancienne. La réponse a toujours la forme :

```json
{ "data": [...], "total": 12, "page": 0, "limit": 20 }
```

### Choix REST

- Noms de ressources au **pluriel** (`/users`, `/models`, `/evaluations`, `/tags`).
- Les relations sont des **sous-ressources** : `/users/{id}/models`, `/tags/{tag}/models`, et pour la partie 2 `/models/{id}/evaluations` et `/users/{id}/evaluations`.
- **GET** pour lire (sûr + idempotent), **POST** pour créer (ni l'un ni l'autre, renvoie 201), **PATCH** pour la mise à jour vu qu'on n'envoie que les champs modifiés (PUT voudrait dire remplacer toute la ressource), **DELETE** pour supprimer (idempotent : la 2e fois on a juste un 404).
- Les id sont générés par le serveur : 24 caractères hexa (genre ObjectId mongo).

### Erreurs

Toutes les erreurs renvoient `{"error": "CODE"}` (avec parfois un `detail` pour savoir quel champ pose problème).

| Code | HTTP | Quand |
|---|---|---|
| `PARAMS_NOT_VALID` | 400 | id mal formé dans l'URL (`/users/abc`), ou `page`/`limit` invalides |
| `BODY_NOT_VALID` | 400 | JSON cassé, champ manquant/invalide, clé inconnue, `email` dans un PATCH user, `owner` dans un PATCH modèle, email déjà utilisé, owner qui n'existe pas |
| `RESOURCE_NOT_FOUND` | 404 | l'id est bien formé mais n'existe pas |
| `PATH_NOT_FOUND` | 404 | route inexistante (405 si la route existe mais pas avec ce verbe) |
| `SERVER_ERROR` | 500 | exception non prévue |

Petit détail : si l'`owner` d'un modèle n'existe pas, on renvoie `BODY_NOT_VALID` et pas `RESOURCE_NOT_FOUND`, parce que l'id est dans le body et pas dans l'URL. Le sujet réserve `RESOURCE_NOT_FOUND` aux requêtes avec un `{id}` dans le chemin.

### Suppression d'un utilisateur

Quand on supprime un user, **ses modèles et ses évaluations sont supprimés aussi** (cascade), et les évaluations faites par d'autres sur ses modèles partent avec les modèles.

Pourquoi : `owner` et `author` sont obligatoires dans le sujet, donc garder un modèle ou une évaluation sans auteur casserait le format des réponses (`owner` doit être un User Preview). On aurait pu les rattacher à un compte "utilisateur supprimé", mais c'est plus compliqué pour pas grand chose dans le cadre du devoir. La cascade est gérée dans `models.py` (`cascade="all, delete-orphan"` + `ondelete="CASCADE"`), donc **rien à faire de ce côté dans la partie 2**, c'est déjà testé.

### Exemples rapides (curl)

```bash
curl http://127.0.0.1:8000/users?limit=5

curl -X POST http://127.0.0.1:8000/users -H "Content-Type: application/json" \
  -d '{"title":"mr","firstName":"Omar","lastName":"Tazi","email":"omar@example.com"}'

curl -X POST http://127.0.0.1:8000/models -H "Content-Type: application/json" \
  -d '{"name":"bert-darija","framework":"pytorch","version":"1.0.0","owner":"<id du user>","tags":["nlp"]}'

curl -X PATCH http://127.0.0.1:8000/models/<id> -H "Content-Type: application/json" -d '{"downloads":42}'

curl http://127.0.0.1:8000/tags/nlp/models
```

---

## Partie 2 - ce qu'il te reste à faire

Tout est déjà préparé, la table `Evaluation` existe dans `models.py` et les routes sont déclarées dans `routers/evaluations.py` (elles renvoient 501 pour l'instant). Il faut juste remplir.

### 1. Le schéma de validation (`app/schemas.py`, en bas du fichier)

Écrire `EvaluationCreate` (hérite de `Strict`) :

- `metric` : `Literal["accuracy", "f1", "auc", "rmse", "mae"]`
- `value` : `float`
- `datasetName` : 2-100 caractères, optionnel
- `comment` : 2-500 caractères, optionnel
- `author` : `ObjectId`
- `model` : `ObjectId`

Et un `@model_validator(mode="after")` qui vérifie que `value` est entre 0 et 1 pour accuracy/f1/auc, et >= 0 pour rmse/mae (lever un `ValueError`, ça donnera automatiquement `BODY_NOT_VALID`).

### 2. Le serializer (`app/serializers.py`, en bas)

Une fonction `evaluation(e)` qui renvoie :

```python
{
    "id": e.id, "metric": e.metric, "value": e.value,
    "datasetName": e.datasetName, "comment": e.comment,
    "author": user_preview(e.author),
    "model": e.model_id,
    "publishDate": iso(e.publishDate),
}
```

### 3. Les routes (`app/routers/evaluations.py`)

Remplacer chaque `_todo()` par le vrai code. Il y a des indications en commentaire dans chaque fonction, et `routers/ml_models.py` fait exactement la même chose pour les modèles, tu peux t'en inspirer :

| Méthode | Route | À faire |
|---|---|---|
| GET | `/evaluations` | liste paginée triée par `publishDate` desc |
| GET | `/models/{model_id}/evaluations` | `get_or_404` sur le modèle puis filtrer |
| GET | `/users/{user_id}/evaluations` | pareil avec l'auteur |
| POST | `/evaluations` | vérifier que author et model existent (sinon `BODY_NOT_VALID`), renvoyer 201 |
| DELETE | `/evaluations/{evaluation_id}` | renvoyer `{"id": ...}` |

Pas de PATCH pour les évaluations, le sujet ne le demande pas.

Une fois fini, tu peux supprimer la fonction `_todo()` et les `# noqa`.

### 4. Tests avec Postman (point **e** du sujet)

Il faut montrer **toutes** les fonctionnalités (les miennes aussi). L'idée :

1. `python seed.py` pour avoir une base propre, puis `uvicorn app.main:app --reload`
2. Faire une collection Postman avec un dossier par ressource (Users, Models, Evaluations, Tags)
3. Pour chaque route : un cas qui marche + au moins un cas d'erreur. Les 5 erreurs doivent apparaître au moins une fois :
   - `PARAMS_NOT_VALID` : `GET /users/123`
   - `BODY_NOT_VALID` : `POST /users` sans email, ou `PATCH /users/{id}` avec un email
   - `RESOURCE_NOT_FOUND` : `GET /models/aaaaaaaaaaaaaaaaaaaaaaaa`
   - `PATH_NOT_FOUND` : `GET /blabla`
   - `SERVER_ERROR` : difficile à provoquer volontairement, on peut juste l'expliquer dans le rapport (voir `errors.py`)
4. Montrer aussi la suppression en cascade : supprimer un user puis faire un GET sur un de ses modèles -> 404
5. Exporter la collection en JSON et la mettre dans un dossier `postman/` du repo

### 5. Le rapport PDF

Nom : `REST_API_NOM1_NOM2.pdf`. Dedans :

- captures d'écran des étapes (lancement, Swagger, requêtes Postman)
- explications : on peut reprendre les parties "Choix REST", "Erreurs" et "Suppression d'un utilisateur" de ce README
- le lien du repo GitHub

---

## Avancement

- [x] Setup projet, base SQLite
- [x] Gestion des erreurs (5 codes)
- [x] Pagination
- [x] Users (liste, détail, création, update, suppression + cascade)
- [x] Modèles ML (liste, par user, par tag, détail, création, update, suppression)
- [x] Tags
- [ ] Évaluations
- [ ] Collection Postman + captures
- [ ] Rapport PDF

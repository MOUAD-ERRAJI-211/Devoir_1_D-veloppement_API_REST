from unittest.mock import patch


def create_user(client, email="a.user@example.com"):
    response = client.post(
        "/users",
        json={"firstName": "Ahmed", "lastName": "Alami", "email": email},
    )
    assert response.status_code == 201
    return response.json()


def create_model(client, owner_id, name="model-test", tags=None):
    response = client.post(
        "/models",
        json={
            "name": name,
            "framework": "sklearn",
            "version": "1.0.0",
            "owner": owner_id,
            "tags": tags or [],
        },
    )
    assert response.status_code == 201
    return response.json()


def create_evaluation(client, author_id, model_id, metric="accuracy", value=0.95):
    return client.post(
        "/evaluations",
        json={
            "metric": metric,
            "value": value,
            "author": author_id,
            "model": model_id,
            "datasetName": "Test Dataset",
            "comment": "Good performance",
        },
    )


def test_users_crud_and_user_models_route(client):
    user = create_user(client)
    other_user = create_user(client, "other.user@example.com")
    model = create_model(client, user["id"], tags=["NLP"])

    page = client.get("/users?limit=5").json()
    assert page["total"] == 2
    assert page["page"] == 0
    assert page["limit"] == 5
    user_preview = next(row for row in page["data"] if row["id"] == user["id"])
    assert set(user_preview) == {"id", "title", "firstName", "lastName", "picture"}
    user_full = client.get(f"/users/{user['id']}").json()
    assert set(user_full) == {
        "id", "title", "firstName", "lastName", "picture", "email",
        "organization", "dateOfBirth", "registerDate", "phone", "location",
    }
    assert user_full["email"] == user["email"]
    assert client.get(f"/users/{user['id']}/models").json()["data"][0]["id"] == model["id"]

    updated = client.patch(f"/users/{user['id']}", json={"organization": "INPT"})
    assert updated.status_code == 200
    assert updated.json()["organization"] == "INPT"

    deleted = client.delete(f"/users/{other_user['id']}")
    assert deleted.status_code == 200
    assert deleted.json() == {"id": other_user["id"]}


def test_timezone_rejects_offsets_beyond_valid_range(client):
    valid = client.post(
        "/users",
        json={
            "firstName": "Valid",
            "lastName": "Timezone",
            "email": "valid.timezone@example.com",
            "location": {"timezone": "+14:00"},
        },
    )
    invalid = client.post(
        "/users",
        json={
            "firstName": "Invalid",
            "lastName": "Timezone",
            "email": "invalid.timezone@example.com",
            "location": {"timezone": "+14:01"},
        },
    )
    assert valid.status_code == 201
    assert invalid.status_code == 400
    assert invalid.json()["error"] == "BODY_NOT_VALID"


def test_models_crud_and_tag_routes(client):
    user = create_user(client)
    first = create_model(client, user["id"], "first-model", ["NLP", "classification"])
    second = create_model(client, user["id"], "second-model", ["nlp"])

    models = client.get("/models?limit=5").json()
    assert models["total"] == 2
    assert models["data"][0]["id"] == second["id"]
    model_preview = next(row for row in models["data"] if row["id"] == first["id"])
    assert set(model_preview) == {
        "id", "name", "description", "framework", "version", "downloads",
        "tags", "publishDate", "owner",
    }
    model_full = client.get(f"/models/{first['id']}").json()
    assert set(model_full) == {
        "id", "name", "description", "framework", "version", "artifactUrl",
        "downloads", "tags", "publishDate", "owner",
    }
    assert model_full["artifactUrl"] is None

    updated = client.patch(f"/models/{first['id']}", json={"downloads": 7})
    assert updated.status_code == 200
    assert updated.json()["downloads"] == 7

    assert client.get("/tags?limit=5").json()["data"] == ["classification", "nlp"]
    tagged_models = client.get("/tags/nlp/models").json()
    assert tagged_models["total"] == 2
    assert client.get(f"/users/{user['id']}/models").json()["total"] == 2

    deleted = client.delete(f"/models/{first['id']}")
    assert deleted.status_code == 200
    assert deleted.json() == {"id": first["id"]}


def test_evaluation_routes_structure_sorting_and_filters(client):
    author = create_user(client)
    owner = create_user(client, "owner@example.com")
    model = create_model(client, owner["id"])
    first = create_evaluation(client, author["id"], model["id"])
    assert first.status_code == 201
    first_evaluation = first.json()
    second = create_evaluation(client, author["id"], model["id"], "f1", 0.8)
    assert second.status_code == 201
    second_evaluation = second.json()

    assert set(first_evaluation) == {
        "id", "metric", "value", "datasetName", "comment", "author", "model", "publishDate"
    }
    assert first_evaluation["author"] == {
        "id": author["id"],
        "title": "",
        "firstName": "Ahmed",
        "lastName": "Alami",
        "picture": None,
    }
    assert first_evaluation["model"] == model["id"]
    assert first_evaluation["publishDate"].endswith("Z")

    all_evaluations = client.get("/evaluations?limit=5").json()
    assert all_evaluations["total"] == 2
    assert all_evaluations["data"][0]["id"] == second_evaluation["id"]
    assert client.get(f"/models/{model['id']}/evaluations").json()["total"] == 2
    assert client.get(f"/users/{author['id']}/evaluations").json()["total"] == 2

    deleted = client.delete(f"/evaluations/{first_evaluation['id']}")
    assert deleted.status_code == 200
    assert deleted.json() == {"id": first_evaluation["id"]}


def test_evaluation_pagination_counts_filtered_rows_before_page(client):
    author = create_user(client)
    owner = create_user(client, "owner@example.com")
    other_author = create_user(client, "other.author@example.com")
    model = create_model(client, owner["id"])
    other_model = create_model(client, owner["id"], "other-model")
    for _ in range(6):
        assert create_evaluation(client, author["id"], model["id"]).status_code == 201
    assert create_evaluation(client, other_author["id"], other_model["id"]).status_code == 201

    all_page = client.get("/evaluations?page=1&limit=5").json()
    model_page = client.get(f"/models/{model['id']}/evaluations?page=1&limit=5").json()
    user_page = client.get(f"/users/{author['id']}/evaluations?page=1&limit=5").json()
    assert (all_page["total"], len(all_page["data"]), all_page["page"]) == (7, 2, 1)
    assert (model_page["total"], len(model_page["data"]), model_page["page"]) == (6, 1, 1)
    assert (user_page["total"], len(user_page["data"]), user_page["page"]) == (6, 1, 1)
    assert client.get("/evaluations").json()["limit"] == 20


def test_evaluation_defaults_metric_limits_and_referenced_resources(client):
    author = create_user(client)
    owner = create_user(client, "owner@example.com")
    model = create_model(client, owner["id"])

    for metric, value in (("accuracy", 0), ("f1", 1), ("auc", 0.5), ("rmse", 0), ("mae", 12)):
        response = client.post(
            "/evaluations",
            json={"metric": metric, "value": value, "author": author["id"], "model": model["id"]},
        )
        assert response.status_code == 201
        assert response.json()["datasetName"] is None
        assert response.json()["comment"] is None

    for metric, value in (("accuracy", -0.01), ("f1", 1.01), ("auc", 2), ("rmse", -1), ("mae", -0.1)):
        response = client.post(
            "/evaluations",
            json={"metric": metric, "value": value, "author": author["id"], "model": model["id"]},
        )
        assert response.status_code == 400
        assert response.json()["error"] == "BODY_NOT_VALID"

    for field, value in (("datasetName", "x"), ("comment", "x")):
        response = client.post(
            "/evaluations",
            json={
                "metric": "accuracy",
                "value": 0.5,
                "author": author["id"],
                "model": model["id"],
                field: value,
            },
        )
        assert response.json()["error"] == "BODY_NOT_VALID"

    invalid_author = client.post(
        "/evaluations",
        json={"metric": "auc", "value": 0.9, "author": "a" * 24, "model": model["id"]},
    )
    invalid_model = client.post(
        "/evaluations",
        json={"metric": "auc", "value": 0.9, "author": author["id"], "model": "b" * 24},
    )
    assert invalid_author.json()["error"] == "BODY_NOT_VALID"
    assert invalid_model.json()["error"] == "BODY_NOT_VALID"


def test_cascade_deletion_removes_owned_models_and_evaluations(client):
    author = create_user(client)
    owner = create_user(client, "owner@example.com")
    model = create_model(client, owner["id"])
    create_evaluation(client, author["id"], model["id"])

    assert client.delete(f"/users/{owner['id']}").status_code == 200
    assert client.get(f"/models/{model['id']}").json() == {"error": "RESOURCE_NOT_FOUND"}
    assert client.get(f"/models/{model['id']}/evaluations").json() == {
        "error": "RESOURCE_NOT_FOUND"
    }
    assert client.get("/evaluations").json()["total"] == 0


def test_required_errors_invalid_ids_paths_and_forbidden_updates(client):
    user = create_user(client)
    model = create_model(client, user["id"])
    assert client.get("/users/not-an-id").json()["error"] == "PARAMS_NOT_VALID"
    assert client.get(f"/models/{'a' * 24}").json()["error"] == "RESOURCE_NOT_FOUND"
    assert client.delete(f"/evaluations/{'b' * 24}").json()["error"] == "RESOURCE_NOT_FOUND"
    assert client.get(f"/models/{'a' * 24}/evaluations").json()["error"] == "RESOURCE_NOT_FOUND"
    assert client.get(f"/users/{'b' * 24}/evaluations").json()["error"] == "RESOURCE_NOT_FOUND"
    assert client.get("/not-a-route").json()["error"] == "PATH_NOT_FOUND"
    assert client.get("/users?page=-1").json()["error"] == "PARAMS_NOT_VALID"
    assert client.get("/users?limit=4").json()["error"] == "PARAMS_NOT_VALID"
    assert client.post("/evaluations", json={}).json()["error"] == "BODY_NOT_VALID"
    assert client.post(
        "/evaluations",
        json={"metric": "invalid", "value": 0.5, "author": user["id"], "model": model["id"]},
    ).json()["error"] == "BODY_NOT_VALID"
    assert client.patch(f"/users/{user['id']}", json={"email": "new@example.com"}).json()[
        "error"
    ] == "BODY_NOT_VALID"
    assert client.patch(f"/models/{model['id']}", json={"owner": user["id"]}).json()[
        "error"
    ] == "BODY_NOT_VALID"


def test_evaluation_text_field_length_limits(client):
    author = create_user(client)
    owner = create_user(client, "owner@example.com")
    model = create_model(client, owner["id"])
    for dataset_name, comment in (("ab", "ok"), ("d" * 100, "c" * 500)):
        response = client.post(
            "/evaluations",
            json={
                "metric": "accuracy",
                "value": 0.5,
                "author": author["id"],
                "model": model["id"],
                "datasetName": dataset_name,
                "comment": comment,
            },
        )
        assert response.status_code == 201
    for dataset_name, comment in (("d" * 101, "ok"), ("valid", "c" * 501)):
        response = client.post(
            "/evaluations",
            json={
                "metric": "accuracy",
                "value": 0.5,
                "author": author["id"],
                "model": model["id"],
                "datasetName": dataset_name,
                "comment": comment,
            },
        )
        assert response.status_code == 400
        assert response.json()["error"] == "BODY_NOT_VALID"


def test_unexpected_error_is_sanitized(client):
    with patch("app.routers.evaluations.paginate", side_effect=RuntimeError("private detail")):
        response = client.get("/evaluations")
    assert response.status_code == 500
    assert response.json() == {"error": "SERVER_ERROR"}
    assert "private detail" not in response.text


def test_swagger_is_available(client):
    assert client.get("/docs").status_code == 200

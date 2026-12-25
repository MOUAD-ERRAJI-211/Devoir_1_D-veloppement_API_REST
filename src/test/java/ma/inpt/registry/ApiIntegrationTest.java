package ma.inpt.registry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests fonctionnels de l'API (application complete + base H2 en memoire). */
@SpringBootTest(properties = "app.seed.enabled=false")
@AutoConfigureMockMvc
class ApiIntegrationTest extends ApiTestSupport {

    private static final String A24 = "a".repeat(24);
    private static final String B24 = "b".repeat(24);

    @Test
    void usersCrudAndUserModelsRoute() throws Exception {
        String user = createUser("a.user@example.com");
        String other = createUser("other.user@example.com");
        String model = createModel(user, "model-test", "[\"NLP\"]");

        Res page = get("/users?limit=5");
        assertThat(page.status()).isEqualTo(200);
        assertThat((Integer) page.json("$.total")).isEqualTo(2);
        assertThat((Integer) page.json("$.page")).isEqualTo(0);
        assertThat((Integer) page.json("$.limit")).isEqualTo(5);
        Map<String, Object> preview = page.json("$.data[0]");
        assertThat(preview.keySet()).containsExactlyInAnyOrder("id", "title", "firstName", "lastName", "picture");

        Res full = get("/users/" + user);
        Map<String, Object> fullUser = full.json("$");
        assertThat(fullUser.keySet()).containsExactlyInAnyOrder("id", "title", "firstName", "lastName", "picture",
                "email", "organization", "dateOfBirth", "registerDate", "phone", "location");
        assertThat((String) full.json("$.email")).isEqualTo("a.user@example.com");
        assertThat((String) get("/users/" + user + "/models").json("$.data[0].id")).isEqualTo(model);

        Res updated = patch("/users/" + user, "{\"organization\": \"INPT\"}");
        assertThat(updated.status()).isEqualTo(200);
        assertThat((String) updated.json("$.organization")).isEqualTo("INPT");

        Res deleted = delete("/users/" + other);
        assertThat(deleted.status()).isEqualTo(200);
        assertThat(deleted.body()).isEqualTo("{\"id\":\"" + other + "\"}");
    }

    @Test
    void timezoneRejectsOffsetsBeyondValidRange() throws Exception {
        Res valid = post("/users", """
                {"firstName": "Valid", "lastName": "Timezone", "email": "valid.tz@example.com",
                 "location": {"timezone": "+14:00"}}""");
        Res invalid = post("/users", """
                {"firstName": "Invalid", "lastName": "Timezone", "email": "invalid.tz@example.com",
                 "location": {"timezone": "+14:01"}}""");
        assertThat(valid.status()).isEqualTo(201);
        assertThat(invalid.status()).isEqualTo(400);
        assertThat((String) invalid.json("$.error")).isEqualTo("BODY_NOT_VALID");
    }

    @Test
    void modelsCrudAndTagRoutes() throws Exception {
        String user = createUser("a.user@example.com");
        String first = createModel(user, "first-model", "[\"NLP\", \"classification\"]");
        String second = createModel(user, "second-model", "[\"nlp\"]");

        Res models = get("/models?limit=5");
        assertThat((Integer) models.json("$.total")).isEqualTo(2);
        assertThat((String) models.json("$.data[0].id")).isEqualTo(second); // plus recent d'abord
        Map<String, Object> preview = models.json("$.data[1]");
        assertThat(preview.keySet()).containsExactlyInAnyOrder("id", "name", "description", "framework",
                "version", "downloads", "tags", "publishDate", "owner");

        Res full = get("/models/" + first);
        Map<String, Object> fullModel = full.json("$");
        assertThat(fullModel.keySet()).containsExactlyInAnyOrder("id", "name", "description", "framework",
                "version", "artifactUrl", "downloads", "tags", "publishDate", "owner");
        assertThat(fullModel.get("artifactUrl")).isNull();

        Res updated = patch("/models/" + first, "{\"downloads\": 7}");
        assertThat(updated.status()).isEqualTo(200);
        assertThat((Integer) updated.json("$.downloads")).isEqualTo(7);

        List<String> tags = get("/tags?limit=5").json("$.data");
        assertThat(tags).containsExactly("classification", "nlp");
        assertThat((Integer) get("/tags/nlp/models").json("$.total")).isEqualTo(2);
        assertThat((Integer) get("/users/" + user + "/models").json("$.total")).isEqualTo(2);

        Res deleted = delete("/models/" + first);
        assertThat(deleted.status()).isEqualTo(200);
        assertThat((String) deleted.json("$.id")).isEqualTo(first);
    }

    @Test
    void evaluationRoutesStructureSortingAndFilters() throws Exception {
        String author = createUser("a.user@example.com");
        String owner = createUser("owner@example.com");
        String model = createModel(owner, "model-test", "[]");
        Res first = createEvaluation(author, model, "accuracy", 0.95);
        assertThat(first.status()).isEqualTo(201);
        Res second = createEvaluation(author, model, "f1", 0.8);
        assertThat(second.status()).isEqualTo(201);

        Map<String, Object> evaluation = first.json("$");
        assertThat(evaluation.keySet()).containsExactlyInAnyOrder("id", "metric", "value", "datasetName",
                "comment", "author", "model", "publishDate");
        Map<String, Object> authorPreview = first.json("$.author");
        assertThat(authorPreview).containsEntry("id", author).containsEntry("title", "")
                .containsEntry("firstName", "Ahmed").containsEntry("lastName", "Alami")
                .containsEntry("picture", null);
        assertThat((String) first.json("$.model")).isEqualTo(model);
        assertThat((String) first.json("$.publishDate")).endsWith("Z");

        Res all = get("/evaluations?limit=5");
        assertThat((Integer) all.json("$.total")).isEqualTo(2);
        assertThat((String) all.json("$.data[0].id")).isEqualTo(second.json("$.id"));
        assertThat((Integer) get("/models/" + model + "/evaluations").json("$.total")).isEqualTo(2);
        assertThat((Integer) get("/users/" + author + "/evaluations").json("$.total")).isEqualTo(2);

        String firstId = first.json("$.id");
        Res deleted = delete("/evaluations/" + firstId);
        assertThat(deleted.status()).isEqualTo(200);
        assertThat((String) deleted.json("$.id")).isEqualTo(firstId);
    }

    @Test
    void evaluationPaginationCountsFilteredRowsBeforePage() throws Exception {
        String author = createUser("a.user@example.com");
        String owner = createUser("owner@example.com");
        String otherAuthor = createUser("other.author@example.com");
        String model = createModel(owner, "model-test", "[]");
        String otherModel = createModel(owner, "other-model", "[]");
        for (int i = 0; i < 6; i++) {
            assertThat(createEvaluation(author, model, "accuracy", 0.9).status()).isEqualTo(201);
        }
        assertThat(createEvaluation(otherAuthor, otherModel, "accuracy", 0.9).status()).isEqualTo(201);

        Res all = get("/evaluations?page=1&limit=5");
        Res byModel = get("/models/" + model + "/evaluations?page=1&limit=5");
        Res byUser = get("/users/" + author + "/evaluations?page=1&limit=5");
        assertThat(List.of(all.json("$.total"), ((List<?>) all.json("$.data")).size(), all.json("$.page")))
                .containsExactly(7, 2, 1);
        assertThat(List.of(byModel.json("$.total"), ((List<?>) byModel.json("$.data")).size(), byModel.json("$.page")))
                .containsExactly(6, 1, 1);
        assertThat(List.of(byUser.json("$.total"), ((List<?>) byUser.json("$.data")).size(), byUser.json("$.page")))
                .containsExactly(6, 1, 1);
        assertThat((Integer) get("/evaluations").json("$.limit")).isEqualTo(20);
    }

    @Test
    void evaluationDefaultsMetricLimitsAndReferencedResources() throws Exception {
        String author = createUser("a.user@example.com");
        String owner = createUser("owner@example.com");
        String model = createModel(owner, "model-test", "[]");
        String body = "{\"metric\": \"%s\", \"value\": %s, \"author\": \"%s\", \"model\": \"%s\"}";

        for (Object[] ok : new Object[][]{{"accuracy", 0}, {"f1", 1}, {"auc", 0.5}, {"rmse", 0}, {"mae", 12}}) {
            Res r = post("/evaluations", body.formatted(ok[0], ok[1], author, model));
            assertThat(r.status()).isEqualTo(201);
            assertThat((Object) r.json("$.datasetName")).isNull();
            assertThat((Object) r.json("$.comment")).isNull();
        }
        for (Object[] bad : new Object[][]{{"accuracy", -0.01}, {"f1", 1.01}, {"auc", 2}, {"rmse", -1}, {"mae", -0.1}}) {
            Res r = post("/evaluations", body.formatted(bad[0], bad[1], author, model));
            assertThat(r.status()).isEqualTo(400);
            assertThat((String) r.json("$.error")).isEqualTo("BODY_NOT_VALID");
        }
        for (String field : List.of("datasetName", "comment")) {
            Res r = post("/evaluations", """
                    {"metric": "accuracy", "value": 0.5, "author": "%s", "model": "%s", "%s": "x"}"""
                    .formatted(author, model, field));
            assertThat((String) r.json("$.error")).isEqualTo("BODY_NOT_VALID");
        }
        assertThat((String) post("/evaluations", body.formatted("auc", 0.9, A24, model)).json("$.error"))
                .isEqualTo("BODY_NOT_VALID");
        assertThat((String) post("/evaluations", body.formatted("auc", 0.9, author, B24)).json("$.error"))
                .isEqualTo("BODY_NOT_VALID");
    }

    @Test
    void cascadeDeletionRemovesOwnedModelsAndEvaluations() throws Exception {
        String author = createUser("a.user@example.com");
        String owner = createUser("owner@example.com");
        String model = createModel(owner, "model-test", "[\"nlp\"]");
        assertThat(createEvaluation(author, model, "accuracy", 0.95).status()).isEqualTo(201);

        assertThat(delete("/users/" + owner).status()).isEqualTo(200);
        assertThat((String) get("/models/" + model).json("$.error")).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat((String) get("/models/" + model + "/evaluations").json("$.error")).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat((Integer) get("/evaluations").json("$.total")).isEqualTo(0);
        assertThat((Integer) get("/tags").json("$.total")).isEqualTo(0);
    }

    @Test
    void requiredErrorsInvalidIdsPathsAndForbiddenUpdates() throws Exception {
        String user = createUser("a.user@example.com");
        String model = createModel(user, "model-test", "[]");
        assertThat(error(get("/users/not-an-id"), 400)).isEqualTo("PARAMS_NOT_VALID");
        assertThat(error(get("/models/" + A24), 404)).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(error(delete("/evaluations/" + B24), 404)).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(error(get("/models/" + A24 + "/evaluations"), 404)).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(error(get("/users/" + B24 + "/evaluations"), 404)).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(error(get("/not-a-route"), 404)).isEqualTo("PATH_NOT_FOUND");
        assertThat(error(get("/users?page=-1"), 400)).isEqualTo("PARAMS_NOT_VALID");
        assertThat(error(get("/users?limit=4"), 400)).isEqualTo("PARAMS_NOT_VALID");
        assertThat(error(get("/users?limit=abc"), 400)).isEqualTo("PARAMS_NOT_VALID");
        assertThat(error(post("/evaluations", "{}"), 400)).isEqualTo("BODY_NOT_VALID");
        assertThat(error(post("/evaluations", "{not json"), 400)).isEqualTo("BODY_NOT_VALID");
        assertThat(error(post("/evaluations", """
                {"metric": "invalid", "value": 0.5, "author": "%s", "model": "%s"}""".formatted(user, model)), 400))
                .isEqualTo("BODY_NOT_VALID");
        assertThat(error(patch("/users/" + user, "{\"email\": \"new@example.com\"}"), 400)).isEqualTo("BODY_NOT_VALID");
        assertThat(error(patch("/models/" + model, "{\"owner\": \"" + user + "\"}"), 400)).isEqualTo("BODY_NOT_VALID");
        assertThat(error(post("/users", "{\"firstName\": \"Ab\", \"lastName\": \"Cd\"}"), 400)).isEqualTo("BODY_NOT_VALID");
        assertThat(error(post("/users", """
                {"firstName": "Ahmed", "lastName": "Alami", "email": "a.user@example.com"}"""), 400))
                .isEqualTo("BODY_NOT_VALID");
    }

    @Test
    void evaluationTextFieldLengthLimits() throws Exception {
        String author = createUser("a.user@example.com");
        String owner = createUser("owner@example.com");
        String model = createModel(owner, "model-test", "[]");
        String body = """
                {"metric": "accuracy", "value": 0.5, "author": "%s", "model": "%s",
                 "datasetName": "%s", "comment": "%s"}""";
        assertThat(post("/evaluations", body.formatted(author, model, "ab", "ok")).status()).isEqualTo(201);
        assertThat(post("/evaluations", body.formatted(author, model, "d".repeat(100), "c".repeat(500))).status())
                .isEqualTo(201);
        assertThat(error(post("/evaluations", body.formatted(author, model, "d".repeat(101), "ok")), 400))
                .isEqualTo("BODY_NOT_VALID");
        assertThat(error(post("/evaluations", body.formatted(author, model, "valid", "c".repeat(501))), 400))
                .isEqualTo("BODY_NOT_VALID");
    }

    @Test
    void errorMessagesFollowAcceptLanguage() throws Exception {
        String bad = "{\"metric\":\"accuracy\",\"value\":1.5,\"author\":\"" + "a".repeat(24)
                + "\",\"model\":\"" + "b".repeat(24) + "\"}";
        var en = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/evaluations")
                .contentType("application/json").header("Accept-Language", "en").content(bad)).andReturn().getResponse();
        var fr = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/evaluations")
                .contentType("application/json").header("Accept-Language", "fr-FR").content(bad)).andReturn().getResponse();
        en.setCharacterEncoding("UTF-8");
        fr.setCharacterEncoding("UTF-8");
        assertThat(en.getStatus()).isEqualTo(400);
        assertThat(fr.getStatus()).isEqualTo(400);
        assertThat(en.getContentAsString()).contains("BODY_NOT_VALID", "request body", "value must be between 0 and 1");
        assertThat(fr.getContentAsString()).contains("BODY_NOT_VALID", "corps de la requête", "value doit être entre 0 et 1");

        var frId = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/users/123")
                .header("Accept-Language", "fr")).andReturn().getResponse();
        frId.setCharacterEncoding("UTF-8");
        assertThat(frId.getContentAsString()).contains("PARAMS_NOT_VALID", "Identifiant « 123 » invalide");
        // langue non geree : anglais par defaut
        var de = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/unknown")
                .header("Accept-Language", "de")).andReturn().getResponse();
        assertThat(de.getContentAsString()).contains("The requested path does not exist");
    }

    @Test
    void swaggerIsAvailable() throws Exception {
        assertThat(get("/v3/api-docs").status()).isEqualTo(200);
        assertThat(mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/docs"))
                .andReturn().getResponse().getStatus()).isIn(200, 302);
    }

    private static String error(Res r, int expectedStatus) {
        assertThat(r.status()).as(r.body()).isEqualTo(expectedStatus);
        return r.json("$.error");
    }
}

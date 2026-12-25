package ma.inpt.registry;

import com.jayway.jsonpath.JsonPath;
import ma.inpt.registry.dao.EvaluationRepository;
import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** Outils communs aux tests : requetes HTTP simulees (MockMvc) et base videe avant chaque test. */
abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private MlModelRepository modelRepository;

    @Autowired
    private UserRepository userRepository;

    /** Reponse simplifiee : code HTTP + corps JSON. */
    protected record Res(int status, String body) {
        <T> T json(String path) {
            return JsonPath.read(body, path);
        }
    }

    @BeforeEach
    void cleanDatabase() {
        evaluationRepository.deleteAll();
        modelRepository.deleteAll();
        userRepository.deleteAll();
    }

    protected Res get(String url) throws Exception {
        return run(mvc.perform(MockMvcRequestBuilders.get(url)).andReturn());
    }

    protected Res delete(String url) throws Exception {
        return run(mvc.perform(MockMvcRequestBuilders.delete(url)).andReturn());
    }

    protected Res post(String url, String json) throws Exception {
        return run(mvc.perform(MockMvcRequestBuilders.post(url).contentType(MediaType.APPLICATION_JSON).content(json)).andReturn());
    }

    protected Res patch(String url, String json) throws Exception {
        return run(mvc.perform(MockMvcRequestBuilders.patch(url).contentType(MediaType.APPLICATION_JSON).content(json)).andReturn());
    }

    private static Res run(MvcResult result) {
        return new Res(result.getResponse().getStatus(),
                new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8));
    }

    protected String createUser(String email) throws Exception {
        Res r = post("/users", """
                {"firstName": "Ahmed", "lastName": "Alami", "email": "%s"}""".formatted(email));
        assertThat(r.status()).isEqualTo(201);
        return r.json("$.id");
    }

    protected String createModel(String ownerId, String name, String tagsJson) throws Exception {
        Res r = post("/models", """
                {"name": "%s", "framework": "sklearn", "version": "1.0.0", "owner": "%s", "tags": %s}"""
                .formatted(name, ownerId, tagsJson));
        assertThat(r.status()).isEqualTo(201);
        return r.json("$.id");
    }

    protected Res createEvaluation(String authorId, String modelId, String metric, double value) throws Exception {
        return post("/evaluations", """
                {"metric": "%s", "value": %s, "author": "%s", "model": "%s",
                 "datasetName": "Test Dataset", "comment": "Good performance"}"""
                .formatted(metric, value, authorId, modelId));
    }
}

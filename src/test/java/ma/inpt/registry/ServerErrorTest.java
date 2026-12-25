package ma.inpt.registry;

import ma.inpt.registry.service.EvaluationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Une exception inattendue renvoie 500 SERVER_ERROR sans exposer de detail interne. */
@SpringBootTest(properties = "app.seed.enabled=false")
@AutoConfigureMockMvc
class ServerErrorTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EvaluationService evaluationService;

    @Test
    void unexpectedErrorIsSanitized() throws Exception {
        when(evaluationService.list(anyInt(), anyInt())).thenThrow(new RuntimeException("private detail"));

        MvcResult result = mvc.perform(get("/evaluations")).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(500);
        assertThat(result.getResponse().getContentAsString())
                .isEqualTo("{\"error\":\"SERVER_ERROR\",\"message\":\"Server error; please try again later.\"}");
        assertThat(result.getResponse().getContentAsString()).doesNotContain("private detail");
    }
}

package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** Point d'entree : verifie rapidement que l'API repond. */
@RestController
@Hidden
public class RootController {

    @GetMapping("/")
    public Map<String, String> root() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("message", "ML Model Registry API");
        body.put("docs", "/docs");
        return body;
    }
}

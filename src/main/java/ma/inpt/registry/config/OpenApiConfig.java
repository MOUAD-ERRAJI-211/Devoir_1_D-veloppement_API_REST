package ma.inpt.registry.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Titre et description de la documentation Swagger (http://localhost:8080/docs). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI registryOpenApi() {
        return new OpenAPI().info(new Info()
                .title("ML Model Registry API")
                .description("Devoir 1 - API REST pour un registre de modeles de Machine Learning "
                        + "(Mouad Erraji, Abdelaziz Lahder)")
                .version("1.0.0"));
    }
}

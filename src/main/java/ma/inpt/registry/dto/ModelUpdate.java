package ma.inpt.registry.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Corps de PATCH /models/{id}. Il n'y a pas de champ owner :
 * le proprietaire ne peut pas etre modifie (cle inconnue -> BODY_NOT_VALID).
 */
public record ModelUpdate(
        @Size(min = 3, max = 50) String name,
        @Size(min = 6, max = 1000) String description,
        @Pattern(regexp = Rules.FRAMEWORK,
                message = "framework must be pytorch, tensorflow, sklearn, xgboost or other") String framework,
        @Pattern(regexp = Rules.VERSION, message = "version must look like 1.0.0") String version,
        @Size(min = 6, max = 200) String artifactUrl,
        @Min(0) Integer downloads,
        List<@NotNull @Size(min = 1, max = 50) String> tags) {

    @JsonIgnore
    @AssertTrue(message = "artifactUrl must be a valid http(s) url")
    public boolean isArtifactUrlValid() {
        return Rules.isUrl(artifactUrl);
    }
}

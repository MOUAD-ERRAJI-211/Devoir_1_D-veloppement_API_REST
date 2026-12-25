package ma.inpt.registry.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Corps de POST /models : owner, name, framework et version sont obligatoires. */
public record ModelCreate(
        @NotNull @Size(min = 3, max = 50) String name,
        @Size(min = 6, max = 1000) String description,
        @NotNull @Pattern(regexp = Rules.FRAMEWORK,
                message = "framework must be pytorch, tensorflow, sklearn, xgboost or other") String framework,
        @NotNull @Pattern(regexp = Rules.VERSION, message = "version must look like 1.0.0") String version,
        @Size(min = 6, max = 200) String artifactUrl,
        @Min(0) Integer downloads,
        List<@NotNull @Size(min = 1, max = 50) String> tags,
        @NotNull @Pattern(regexp = Rules.OBJECT_ID, message = "owner must be a user id (24 hex)") String owner) {

    @JsonIgnore
    @AssertTrue(message = "artifactUrl must be a valid http(s) url")
    public boolean isArtifactUrlValid() {
        return Rules.isUrl(artifactUrl);
    }
}

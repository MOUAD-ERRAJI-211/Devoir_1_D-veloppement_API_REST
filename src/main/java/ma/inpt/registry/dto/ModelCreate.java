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
                message = "{validation.framework}") String framework,
        @NotNull @Pattern(regexp = Rules.VERSION, message = "{validation.version}") String version,
        @Size(min = 6, max = 200) String artifactUrl,
        @Min(0) Integer downloads,
        List<@NotNull @Size(min = 1, max = 50) String> tags,
        @NotNull @Pattern(regexp = Rules.OBJECT_ID, message = "{validation.owner.id}") String owner) {

    @JsonIgnore
    @AssertTrue(message = "{validation.artifactUrl}")
    public boolean isArtifactUrlValid() {
        return Rules.isUrl(artifactUrl);
    }
}

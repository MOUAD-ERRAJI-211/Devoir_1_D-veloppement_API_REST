package ma.inpt.registry.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Corps de POST /evaluations : author, model, metric et value sont obligatoires. */
public record EvaluationCreate(
        @NotNull @Pattern(regexp = Rules.METRIC,
                message = "{validation.metric}") String metric,
        @NotNull Double value,
        @Size(min = 2, max = 100) String datasetName,
        @Size(min = 2, max = 500) String comment,
        @NotNull @Pattern(regexp = Rules.OBJECT_ID, message = "{validation.author.id}") String author,
        @NotNull @Pattern(regexp = Rules.OBJECT_ID, message = "{validation.model.id}") String model) {

    private static final Set<String> BOUNDED = Set.of("accuracy", "f1", "auc");

    /** accuracy, f1, auc : entre 0 et 1 ; rmse, mae : positif ou nul. */
    @JsonIgnore
    @AssertTrue(message = "{validation.value.range}")
    public boolean isValueInRange() {
        if (value == null || metric == null) {
            return true; // deja signale par @NotNull
        }
        if (value.isNaN() || value.isInfinite()) {
            return false;
        }
        return BOUNDED.contains(metric) ? value >= 0 && value <= 1 : value >= 0;
    }
}

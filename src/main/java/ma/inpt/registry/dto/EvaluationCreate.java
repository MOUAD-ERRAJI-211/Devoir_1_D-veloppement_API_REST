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
                message = "metric must be accuracy, f1, auc, rmse or mae") String metric,
        @NotNull Double value,
        @Size(min = 2, max = 100) String datasetName,
        @Size(min = 2, max = 500) String comment,
        @NotNull @Pattern(regexp = Rules.OBJECT_ID, message = "author must be a user id (24 hex)") String author,
        @NotNull @Pattern(regexp = Rules.OBJECT_ID, message = "model must be a model id (24 hex)") String model) {

    private static final Set<String> BOUNDED = Set.of("accuracy", "f1", "auc");

    /** accuracy, f1, auc : entre 0 et 1 ; rmse, mae : positif ou nul. */
    @JsonIgnore
    @AssertTrue(message = "value must be between 0 and 1 for accuracy, f1, auc and >= 0 for rmse, mae")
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

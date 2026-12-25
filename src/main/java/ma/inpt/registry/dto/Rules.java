package ma.inpt.registry.dto;

import java.net.URI;
import java.time.LocalDate;

/** Regles de validation communes aux DTO. */
final class Rules {

    static final String TITLE = "^(mr|miss|dr)?$";
    static final String FRAMEWORK = "^(pytorch|tensorflow|sklearn|xgboost|other)$";
    static final String VERSION = "^\\d+\\.\\d+\\.\\d+$";
    static final String METRIC = "^(accuracy|f1|auc|rmse|mae)$";
    static final String OBJECT_ID = "^[0-9a-f]{24}$";
    static final LocalDate MIN_BIRTH = LocalDate.of(1900, 1, 1);

    private Rules() {
    }

    /** URL absolue http(s) avec un hote. */
    static boolean isUrl(String value) {
        if (value == null) {
            return true;
        }
        try {
            URI uri = new URI(value);
            return ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }

    /** Date ISO entre le 01/01/1900 et aujourd'hui. */
    static boolean isBirthDate(LocalDate date) {
        return date == null || (!date.isBefore(MIN_BIRTH) && !date.isAfter(LocalDate.now()));
    }
}

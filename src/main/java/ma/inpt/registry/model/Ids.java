package ma.inpt.registry.model;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * Identifiants et dates generes automatiquement.
 * Un id est une chaine de 24 caracteres hexadecimaux (comme un ObjectId MongoDB).
 */
public final class Ids {

    public static final String ID_REGEX = "^[0-9a-f]{24}$";
    private static final Pattern ID_PATTERN = Pattern.compile(ID_REGEX);
    private static final SecureRandom RANDOM = new SecureRandom();

    private static Instant last = Instant.EPOCH;

    private Ids() {
    }

    public static String newId() {
        byte[] bytes = new byte[12];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public static boolean isValid(String id) {
        return id != null && ID_PATTERN.matcher(id).matches();
    }

    /**
     * Date courante (precision microseconde) strictement croissante :
     * deux ressources creees tres vite gardent un ordre de tri stable.
     */
    public static synchronized Instant now() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (!now.isAfter(last)) {
            now = last.plus(1, ChronoUnit.MICROS);
        }
        last = now;
        return now;
    }
}

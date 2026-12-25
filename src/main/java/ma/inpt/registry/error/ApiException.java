package ma.inpt.registry.error;

/**
 * Exception metier transformee en reponse JSON par le GlobalExceptionHandler.
 * Le detail n'est pas un texte mais une cle de messages.properties (+ ses arguments) :
 * il est traduit dans la langue du client au moment de construire la reponse.
 */
public class ApiException extends RuntimeException {

    private final ErrorCode code;
    private final String messageKey;
    private final transient Object[] args;

    public ApiException(ErrorCode code) {
        this(code, null);
    }

    public ApiException(ErrorCode code, String messageKey, Object... args) {
        super(code.name());
        this.code = code;
        this.messageKey = messageKey;
        this.args = args;
    }

    public ErrorCode getCode() {
        return code;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getArgs() {
        return args;
    }
}

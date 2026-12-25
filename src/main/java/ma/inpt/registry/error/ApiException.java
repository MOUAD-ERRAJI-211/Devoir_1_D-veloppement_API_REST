package ma.inpt.registry.error;

/** Exception metier transformee en reponse {"error": "CODE"} par le GlobalExceptionHandler. */
public class ApiException extends RuntimeException {

    private final ErrorCode code;
    private final transient Object detail;

    public ApiException(ErrorCode code) {
        this(code, null);
    }

    public ApiException(ErrorCode code, Object detail) {
        super(code.name());
        this.code = code;
        this.detail = detail;
    }

    public ErrorCode getCode() {
        return code;
    }

    public Object getDetail() {
        return detail;
    }
}

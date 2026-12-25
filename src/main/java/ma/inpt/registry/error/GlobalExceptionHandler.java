package ma.inpt.registry.error;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Transforme toutes les exceptions en reponses JSON {"error": "CODE"}
 * avec le code de statut HTTP adapte.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Textes traduits : messages.properties (anglais) et messages_fr.properties (francais). */
    @Autowired
    private MessageSource messageSource;

    /** Erreurs levees par le code (id invalide, ressource absente, proprietaire inconnu...). */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApi(ApiException ex) {
        String detail = ex.getMessageKey() == null ? null : text(ex.getMessageKey(), ex.getArgs());
        return build(ex.getCode(), detail);
    }

    /**
     * @Valid sur le corps : une contrainte n'est pas respectee -> BODY_NOT_VALID.
     * Les messages des annotations ({validation.metric}, {jakarta...Size.message}) ont deja ete
     * traduits par le validateur dans la langue de la requete.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> details = ex.getBindingResult().getAllErrors().stream()
                .map(err -> {
                    Map<String, String> d = new LinkedHashMap<>();
                    // les regles @AssertTrue (isValueInRange, isPictureValid...) sont rattachees au champ concerne
                    d.put("field", err instanceof FieldError fe
                            ? fe.getField().replaceAll("(Valid|InRange)$", "") : err.getObjectName());
                    d.put("msg", String.valueOf(err.getDefaultMessage()));
                    return d;
                })
                .toList();
        return build(ErrorCode.BODY_NOT_VALID, details);
    }

    /** JSON mal forme, type incorrect ou cle inconnue (ex. "email" dans un PATCH) -> BODY_NOT_VALID. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return build(ErrorCode.BODY_NOT_VALID, text("detail.body.unreadable"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return build(ErrorCode.BODY_NOT_VALID, text("detail.body.contentType"));
    }

    /** Parametres d'URL (page, limit...) invalides -> PARAMS_NOT_VALID. */
    @ExceptionHandler({MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HandlerMethodValidationException.class,
            ConstraintViolationException.class})
    public ResponseEntity<ErrorResponse> handleParams(Exception ex) {
        return build(ErrorCode.PARAMS_NOT_VALID, null);
    }

    /** Chemin inexistant -> PATH_NOT_FOUND. */
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ErrorResponse> handleNoPath(Exception ex) {
        return build(ErrorCode.PATH_NOT_FOUND, null);
    }

    /** Le chemin existe mais pas avec ce verbe HTTP -> 405 + PATH_NOT_FOUND. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethod(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ErrorResponse(ErrorCode.PATH_NOT_FOUND.name(),
                        text("error.PATH_NOT_FOUND"), text("detail.method.notAllowed")));
    }

    /** Toute autre exception : on la journalise, sans exposer de detail interne au client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Erreur non geree", ex);
        return build(ErrorCode.SERVER_ERROR, null);
    }

    private ResponseEntity<ErrorResponse> build(ErrorCode code, Object detail) {
        return ResponseEntity.status(code.status())
                .body(new ErrorResponse(code.name(), text("error." + code.name()), detail));
    }

    /** Traduit une cle dans la langue de la requete (en-tete Accept-Language). */
    private String text(String key, Object... args) {
        return messageSource.getMessage(key, args, key, LocaleContextHolder.getLocale());
    }
}

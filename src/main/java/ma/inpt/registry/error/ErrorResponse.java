package ma.inpt.registry.error;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Format unique des erreurs : {"error": "CODE"} (+ "detail" quand il aide le client). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(String error, Object detail) {
}

package ma.inpt.registry.error;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Format unique des erreurs :
 * {"error": "CODE", "message": "texte traduit", "detail": ...}.
 * "error" est stable (pour les programmes), "message" et "detail" sont dans la langue du client.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(String error, String message, Object detail) {
}

package ma.inpt.registry.error;

import org.springframework.http.HttpStatus;

/** Les erreurs demandees par le sujet et leur code de statut HTTP. */
public enum ErrorCode {

    PARAMS_NOT_VALID(HttpStatus.BAD_REQUEST),      // parametre d'URL invalide
    BODY_NOT_VALID(HttpStatus.BAD_REQUEST),        // corps de requete invalide
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND),      // {id} valide mais absent
    PATH_NOT_FOUND(HttpStatus.NOT_FOUND),          // chemin inexistant
    SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR); // erreur inattendue

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}

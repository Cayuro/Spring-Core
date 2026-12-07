package web;

/**
 * El usuario está autenticado, pero intenta operar sobre un recurso que no le pertenece (403).
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}

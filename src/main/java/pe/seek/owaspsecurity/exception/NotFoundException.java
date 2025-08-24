package pe.seek.owaspsecurity.exception;

/**
 * Excepción para recursos no encontrados. Devuelve 404 vía el handler global.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}

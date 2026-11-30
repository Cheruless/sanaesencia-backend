package cl.sanaesencia.common.error;

/**
 * 409: conflicto con el estado actual del recurso (duplicados, stock, solapes).
 */
public class ConflictoException extends ApiException {

    public ConflictoException(String codigo, String mensaje) {
        super(codigo, mensaje, 409);
    }
}
